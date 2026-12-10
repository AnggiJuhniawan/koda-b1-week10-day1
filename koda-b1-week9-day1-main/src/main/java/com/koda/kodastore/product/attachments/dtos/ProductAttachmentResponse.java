package com.koda.kodastore.product.attachments.dtos;

import java.time.Instant;
import java.util.UUID;

import com.koda.kodastore.product.attachments.models.ProductAttachment;

public record ProductAttachmentResponse(

        UUID id,

        long productId,

        String originalFilename,

        String contentType,

        long fileSize,

        Instant createdAt

) {

    public static ProductAttachmentResponse from(
            ProductAttachment attachment) {

        return new ProductAttachmentResponse(
                attachment.id(),
                attachment.productId(),
                attachment.originalFilename(),
                attachment.contentType(),
                attachment.fileSize(),
                attachment.createAt());
    }
}