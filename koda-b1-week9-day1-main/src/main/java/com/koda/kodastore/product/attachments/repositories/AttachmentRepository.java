package com.koda.kodastore.product.attachments.repositories;

import java.util.Optional;
import java.util.UUID;

import com.koda.kodastore.product.attachments.models.ProductAttachment;

public interface AttachmentRepository {
    boolean insertIfAbsent(ProductAttachment attachment);

    Optional<ProductAttachment> findById(UUID fileId);
}
