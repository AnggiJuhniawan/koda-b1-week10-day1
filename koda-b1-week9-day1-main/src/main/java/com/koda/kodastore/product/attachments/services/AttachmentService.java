package com.koda.kodastore.product.attachments.services;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.koda.kodastore.product.attachments.models.ProductAttachment;
import com.koda.kodastore.product.attachments.repositories.AttachmentRepository;
import com.koda.kodastore.storage.services.FileStorageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentService {
    private final AttachmentRepository repository;
    private final FileStorageService storageService;

    // Create
    @Transactional
    public ProductAttachment create(ProductAttachment attachment) {
        registerCompensation(attachment.getId());
        return repository.saveAndFlush(attachment);
    }

    @Transactional(readOnly = true)
    public Optional<ProductAttachment> find(UUID fileId, long productId) {
        return repository.findByIdAndProductId(fileId, productId);
    }

    private void registerCompensation(UUID fileId) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) {
                            cleanupStoredFile(fileId);
                        } else if (status == STATUS_UNKNOWN) {
                            log.error("Unkown Attachment transaction status: fileId={}", fileId);
                        }
                    }
                });
    }

    private void cleanupStoredFile(UUID fileId) {
        try {
            storageService.delete(fileId);

            log.warn("Attachment file removed after rollback: fileId={}", fileId);
        } catch (IOException | RuntimeException e) {
            log.error("Attachment compensation failed: fileId={}", fileId);
        }
    }
}
