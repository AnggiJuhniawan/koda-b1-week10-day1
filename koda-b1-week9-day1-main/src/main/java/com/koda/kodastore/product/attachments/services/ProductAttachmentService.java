package com.koda.kodastore.product.attachments.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodastore.product.attachments.models.AttachmentDownload;
import com.koda.kodastore.product.attachments.models.ProductAttachment;
import com.koda.kodastore.product.exception.ProductNotFoundException;
import com.koda.kodastore.product.repositories.ProductRepository;
import com.koda.kodastore.storage.config.FileStorageProperties;
import com.koda.kodastore.storage.exception.AttachmentException;
import com.koda.kodastore.storage.services.FileStorageService;
import com.koda.kodastore.storage.services.FileValidationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductAttachmentService {

    private final ProductRepository productRepository;

    private final AttachmentMetadataService metadataService;

    private final FileValidationService validationService;

    private final FileStorageService storageService;

    private final FileStorageProperties properties;

    // Maksimal 4 proses staging dan validation bersamaan
    // untuk setiap instance aplikasi.
    private final Semaphore processingPermits = new Semaphore(4);

    // UPLOAD
    public ProductAttachment upload(long productId, MultipartFile file) {
        // 1. Memastikan produk valid dan tersedia.
        requireProduct(productId);

        // 2. Melakukan validasi awal request/file.
        var allowedType = validationService.validateRequest(file);

        // 3. Membatasi concurrent file processing.
        boolean acquired = processingPermits.tryAcquire();
        if (!acquired) {
            throw new AttachmentException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "File processing is busy. Please try again later");
        }

        Path stagedFile = null;
        try {
            // 4. Membuat temporary staging file.
            stagedFile = Files.createTempFile("kodastore-upload-", ".tmp");

            // 5. Menyalin file dengan batas ukuran aktual.
            long actualSize = copyBounded(file, stagedFile);

            // 6. Memeriksa tipe dan struktur konten file.
            validationService.validateContent(stagedFile, allowedType);

            // 7. Membuat identifier dari server.
            UUID fileId = UUID.randomUUID();

            // 8. Menyusun metadata attachment.
            var attachment = new ProductAttachment(
                    fileId,
                    productId,
                    file.getOriginalFilename(),
                    allowedType.contentType(),
                    actualSize,
                    Instant.now());

            // 9. Menyimpan file ke storage.
            storageService.store(fileId, stagedFile);

            ProductAttachment savedAttachment;

            try {
                // Transaction metadata dimulai pada bean yang berbeda.
                savedAttachment = metadataService.create(attachment);
            } catch (RuntimeException e) {
                // Compensation setelah rollback ditangani AttachmentMetadataService.
                log.error(
                        "Attachment metadata transaction failed: fileId={}",
                        fileId,
                        e);
                throw e;
            }

            log.info(
                    "Attachment uploaded: fileId={}, productId={}, size={}",
                    fileId,
                    productId,
                    actualSize);

            return savedAttachment;

        } catch (IOException e) {
            throw new UncheckedIOException("Unable to process attachment", e);

        } finally {
            // 12. Bersihkan temporary staging file & kembalikan permit.
            cleanup(stagedFile);
            if (acquired) {
                processingPermits.release();
            }
        }
    }

    // DOWNLOAD
    public AttachmentDownload download(long productId, UUID fileId) {
        // Memastikan produk valid dan masih tersedia.
        requireProduct(productId);

        // Mencari metadata dan memastikan file milik produk yang dimaksud.
        ProductAttachment attachment = metadataService.find(fileId, productId)
                .orElseThrow(() -> new AttachmentException(
                        HttpStatus.NOT_FOUND,
                        "Attachment not found"));

        try {
            // Mengambil resource file berdasarkan UUID.
            Resource resource = storageService.load(attachment.getId());
            return new AttachmentDownload(attachment, resource);

        } catch (IOException e) {
            throw new UncheckedIOException("Unable to load attachment", e);
        }
    }

    private void requireProduct(long productId) {
        if (productId <= 0) {
            throw new AttachmentException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid product ID");
        }
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    private long copyBounded(MultipartFile file, Path destination) throws IOException {
        long total = 0;

        // Sesuaikan ke getMaxFileSizeBytes() jika FileStorageProperties memakai getter
        // standar JavaBean.
        long maximum = properties.maxFileSizeBytes();

        try (
                InputStream input = file.getInputStream();
                OutputStream output = Files.newOutputStream(destination)) {

            // Tidak membaca seluruh file ke memory sekaligus.
            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                if (bytesRead > maximum - total) {
                    throw new AttachmentException(
                            HttpStatus.CONTENT_TOO_LARGE,
                            "File exceeds maximum allowed size");
                }

                output.write(buffer, 0, bytesRead);
                total += bytesRead;
            }
        }

        if (total == 0) {
            throw new AttachmentException(
                    HttpStatus.BAD_REQUEST,
                    "File must not be empty");
        }

        return total;
    }

    private void cleanup(Path stagedFile) {
        if (stagedFile == null) {
            return;
        }

        try {
            Files.deleteIfExists(stagedFile);
        } catch (IOException e) {
            log.warn("Unable to clean upload staging file", e);
        }
    }
}
