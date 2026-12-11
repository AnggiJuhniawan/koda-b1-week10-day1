package com.koda.kodastore.product.attachments.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import com.koda.kodastore.product.attachments.models.ProductAttachment;
import com.koda.kodastore.product.attachments.repositories.AttachmentRepository;
import com.koda.kodastore.storage.services.FileStorageService;

@SpringBootTest

@ActiveProfiles("dev")
class AttachmentTransactionTest {

    // Temporary directory dikelola oleh JUnit.
    @TempDir
    Path temporaryDirectory;

    // Service penyimpanan binary file.
    @Autowired
    private FileStorageService storageService;

    // Service transaction metadata.
    @Autowired
    private AttachmentMetadataService metadataService;

    // Repository untuk memeriksa hasil akhir database.
    @Autowired
    private AttachmentRepository repository;

    @Test
    void shouldRemoveFileWhenMetadataTransactionRollsBack()
            throws IOException {

        // Membuat identifier file khusus pengujian.
        UUID fileId = UUID.randomUUID();

        // Membuat temporary file.
        Path stagedFile = temporaryDirectory.resolve("test.bin");

        // Menulis sample data untuk pengujian storage.
        // Test ini tidak menguji File Validation.
        Files.writeString(
                stagedFile,
                "Attachment rollback test");

        // Mengambil ukuran aktual file.
        long size = Files.size(stagedFile);

        // Menyimpan file sebelum transaction metadata.
        storageService.store(fileId, stagedFile);

        try {

            // Membuat metadata dengan Product ID yang
            // tidak tersedia melalui identity normal.
            ProductAttachment attachment = new ProductAttachment(
                    fileId,
                    -1L,
                    "test.bin",
                    "application/octet-stream",
                    size,
                    Instant.now());

            // PostgreSQL harus menolak foreign key tersebut.
            assertThrows(
                    DataIntegrityViolationException.class,

                    // Menjalankan transactional metadata operation.
                    () -> metadataService.create(attachment));

            // Memastikan metadata tidak tersimpan.
            assertFalse(repository.existsById(fileId));

            // Memastikan file sudah dihapus oleh compensation.
            assertThrows(
                    IOException.class,
                    () -> storageService.load(fileId));

        } finally {

            // Membersihkan file pengujian jika masih tertinggal.
            storageService.delete(fileId);
        }
    }
}
