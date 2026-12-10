package com.koda.kodastore.product.attachments.models;

import java.time.Instant;
import java.util.UUID;

public record ProductAttachment(
                UUID id,
                long productId,
                String originalFilename,
                String contentType,
                long fileSize,
                Instant createAt) {
}