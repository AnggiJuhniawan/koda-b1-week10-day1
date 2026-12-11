package com.koda.kodastore.product.attachments.controllers;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodastore.product.attachments.dtos.ProductAttachmentResponse;
import com.koda.kodastore.product.attachments.services.ProductAttachmentService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Profile("dev")
@Tag(name = "Product Attachment", description = "Product Upload and Download API")
@RestController
@RequestMapping("/api/v1/products/{productId}/attachments")
@RequiredArgsConstructor
public class ProductAttachmentController {

        private final ProductAttachmentService service;

        @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<ProductAttachmentResponse> upload(
                        @PathVariable("productId") long productId,
                        @RequestParam("file") MultipartFile file) {

                var attachment = service.upload(productId, file);

                URI location = UriComponentsBuilder
                                .fromPath("/api/v1/products/{productId}/attachments/{fileId}/download")
                                .buildAndExpand(productId, attachment.getId())
                                .toUri();

                return ResponseEntity
                                .created(location)
                                .body(ProductAttachmentResponse.from(attachment));
        }

        @GetMapping("/{fileId}/download")
        public ResponseEntity<Resource> download(
                        @PathVariable("productId") long productId,
                        @PathVariable("fileId") UUID fileId) {

                var result = service.download(productId, fileId);
                var metadata = result.metadata();

                String disposition = ContentDisposition
                                .attachment()
                                .filename(metadata.getOriginalFilename(), StandardCharsets.UTF_8)
                                .build()
                                .toString();

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                                .contentLength(metadata.getFileSize())
                                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                                .header("X-Content-Type-Options", "nosniff")
                                .cacheControl(CacheControl.noStore())
                                .body(result.resource());
        }
}