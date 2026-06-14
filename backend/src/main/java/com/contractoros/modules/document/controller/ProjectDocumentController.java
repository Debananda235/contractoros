package com.contractoros.modules.document.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.document.dto.CreateDocumentRequest;
import com.contractoros.modules.document.dto.ProjectDocumentResponse;
import com.contractoros.modules.document.entity.DocumentType;
import com.contractoros.modules.document.service.ProjectDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/documents")
public class ProjectDocumentController {

    private final ProjectDocumentService documentService;

    public ProjectDocumentController(ProjectDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public ApiResponse<List<ProjectDocumentResponse>> getDocuments(@PathVariable Long projectId) {
        return ApiResponse.ok(documentService.getDocuments(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectDocumentResponse> createDocument(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateDocumentRequest request
    ) {
        return ApiResponse.ok("Document created", documentService.createDocument(projectId, request));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectDocumentResponse> uploadDocument(
            @PathVariable Long projectId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) DocumentType docType,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String notes
    ) {
        return ApiResponse.ok(
                "Document uploaded",
                documentService.uploadDocument(projectId, file, docType, title, category, notes)
        );
    }
}
