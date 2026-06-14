package com.contractoros.modules.document.dto;

import com.contractoros.modules.document.entity.DocumentType;

import java.time.Instant;

public record ProjectDocumentResponse(
        Long id,
        Long projectId,
        DocumentType docType,
        String title,
        String fileName,
        String filePath,
        String fileType,
        String category,
        String notes,
        Instant createdAt
) {
}
