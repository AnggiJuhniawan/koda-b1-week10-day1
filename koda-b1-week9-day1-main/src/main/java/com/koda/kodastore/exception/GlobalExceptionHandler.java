package com.koda.kodastore.exception;

import java.io.UncheckedIOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import com.koda.kodastore.common.filter.CorrelationIdFilter;
import com.koda.kodastore.product.exception.InvalidProductRequestException;
import com.koda.kodastore.product.exception.ProductNotFoundException;
import com.koda.kodastore.product.exception.ProductRuleViolationException;
import com.koda.kodastore.storage.exception.AttachmentException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger log = LoggerFactory.getLogger(
                        GlobalExceptionHandler.class);

        // ATTACHMENT VALIDATION

        @ExceptionHandler(AttachmentException.class)
        public ResponseEntity<ProblemDetail> handleAttachment(
                        AttachmentException e) {

                return problem(
                                e.getStatus(),
                                e.getMessage());
        }

        // PRODUCT NOT FOUND

        @ExceptionHandler(ProductNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleNotFound(
                        ProductNotFoundException e) {

                return problem(
                                HttpStatus.NOT_FOUND,
                                e.getMessage());
        }

        // INVALID PRODUCT REQUEST

        @ExceptionHandler(InvalidProductRequestException.class)
        public ResponseEntity<ProblemDetail> handleInvalidRequest(
                        InvalidProductRequestException e) {

                return problem(
                                HttpStatus.BAD_REQUEST,
                                e.getMessage());
        }

        // BUSINESS RULE VIOLATION

        @ExceptionHandler(ProductRuleViolationException.class)
        public ResponseEntity<ProblemDetail> handleBusinessRule(
                        ProductRuleViolationException e) {

                return problem(
                                HttpStatus.valueOf(422),
                                e.getMessage());
        }

        // MAXIMUM UPLOAD SIZE

        @ExceptionHandler(MaxUploadSizeExceededException.class)
        public ResponseEntity<ProblemDetail> handleUploadSize(
                        MaxUploadSizeExceededException e) {

                return problem(
                                HttpStatus.CONTENT_TOO_LARGE,
                                "Upload exceeds the allowed size");
        }

        // MISSING MULTIPART FILE

        @ExceptionHandler(MissingServletRequestPartException.class)
        public ResponseEntity<ProblemDetail> handleMissingPart(
                        MissingServletRequestPartException e) {

                return problem(
                                HttpStatus.BAD_REQUEST,
                                "Required multipart part is missing");
        }

        // FILE SYSTEM ERROR

        @ExceptionHandler(UncheckedIOException.class)
        public ResponseEntity<ProblemDetail> handleStorageError(
                        UncheckedIOException e) {

                // Detail error hanya pada internal server log.
                log.error(
                                "File processing I/O failure",
                                e);

                // Response yang aman untuk client.
                return problem(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "Unable to process file");
        }

        // REUSABLE PROBLEM DETAILS

        private ResponseEntity<ProblemDetail> problem(
                        HttpStatus status,
                        String message) {
                ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                                status,
                                message);

                String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);

                if (correlationId != null) {
                        detail.setProperty("correlationId", correlationId);
                }

                return ResponseEntity
                                .status(status)
                                .contentType(
                                                MediaType.APPLICATION_PROBLEM_JSON)
                                .body(detail);
        }
}