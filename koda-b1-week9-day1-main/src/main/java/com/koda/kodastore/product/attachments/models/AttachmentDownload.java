package com.koda.kodastore.product.attachments.models;

import org.springframework.core.io.Resource;

public record AttachmentDownload(

        ProductAttachment metadata,

        Resource resource

) {
}