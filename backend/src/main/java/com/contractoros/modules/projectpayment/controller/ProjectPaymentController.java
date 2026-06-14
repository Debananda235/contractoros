package com.contractoros.modules.projectpayment.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.projectpayment.dto.CreateProjectPaymentRequest;
import com.contractoros.modules.projectpayment.dto.ProjectPaymentResponse;
import com.contractoros.modules.projectpayment.service.ProjectPaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/payments")
public class ProjectPaymentController {

    private final ProjectPaymentService paymentService;

    public ProjectPaymentController(ProjectPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ApiResponse<List<ProjectPaymentResponse>> getPayments(@PathVariable Long projectId) {
        return ApiResponse.ok(paymentService.getPayments(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectPaymentResponse> createPayment(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateProjectPaymentRequest request
    ) {
        return ApiResponse.ok("Payment recorded", paymentService.createPayment(projectId, request));
    }
}
