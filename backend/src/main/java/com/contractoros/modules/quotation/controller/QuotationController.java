package com.contractoros.modules.quotation.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.quotation.dto.CreateQuotationRequest;
import com.contractoros.modules.quotation.dto.QuotationResponse;
import com.contractoros.modules.quotation.dto.UpdateQuotationStatusRequest;
import com.contractoros.modules.quotation.service.QuotationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/quotations")
public class QuotationController {

    private final QuotationService quotationService;

    public QuotationController(QuotationService quotationService) {
        this.quotationService = quotationService;
    }

    @GetMapping
    public ApiResponse<List<QuotationResponse>> getQuotations(@PathVariable Long projectId) {
        return ApiResponse.ok(quotationService.getQuotations(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<QuotationResponse> createQuotation(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateQuotationRequest request
    ) {
        return ApiResponse.ok("Quotation created", quotationService.createQuotation(projectId, request));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<QuotationResponse> uploadQuotation(
            @PathVariable Long projectId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) LocalDate quotationDate,
            @RequestParam(required = false) BigDecimal amount,
            @RequestParam(required = false) String remarks
    ) {
        return ApiResponse.ok(
                "Quotation uploaded",
                quotationService.uploadQuotation(projectId, file, quotationDate, amount, remarks)
        );
    }

    @PutMapping("/{id}/status")
    public ApiResponse<QuotationResponse> updateStatus(
            @PathVariable Long projectId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateQuotationStatusRequest request
    ) {
        return ApiResponse.ok("Quotation status updated", quotationService.updateStatus(projectId, id, request));
    }

    @PostMapping("/{id}/revise")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<QuotationResponse> reviseQuotation(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        return ApiResponse.ok("Quotation revised", quotationService.reviseQuotation(projectId, id));
    }
}
