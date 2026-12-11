package com.koda.kodastore.product.attachments.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodastore.product.attachments.models.ProductAttachment;

public interface AttachmentRepository extends JpaRepository<ProductAttachment, UUID> {
    // boolean insertIfAbsent(ProductAttachment attachment);

    // Optional<ProductAttachment> findById(UUID fileId);
    Optional<ProductAttachment> findByIdAndProductId(
            UUID id, long productId);
}
