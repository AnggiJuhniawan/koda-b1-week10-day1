package com.koda.kodastore.product.attachments.repositories;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import com.koda.kodastore.product.attachments.models.ProductAttachment;

@Repository
public class InMemoryAttachmentRepository implements AttachmentRepository {
    private final ConcurrentMap<UUID, ProductAttachment> attachments = new ConcurrentHashMap<>();

    @Override
    public boolean insertIfAbsent(ProductAttachment attachment) {
        return attachments.putIfAbsent(
                attachment.id(), attachment) == null;
    }

    @Override
    public Optional<ProductAttachment> findById(UUID fileId) {
        return Optional.ofNullable(attachments.get(fileId));
    }

}
