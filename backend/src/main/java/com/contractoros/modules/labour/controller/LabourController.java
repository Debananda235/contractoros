package com.contractoros.modules.labour.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.labour.dto.*;
import com.contractoros.modules.labour.service.LabourService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/labourers")
public class LabourController {

    private final LabourService labourService;

    public LabourController(LabourService labourService) {
        this.labourService = labourService;
    }

    @GetMapping
    public ApiResponse<List<LabourerResponse>> getLabourers(
            @RequestParam(required = false) Boolean activeOnly
    ) {
        return ApiResponse.ok(labourService.getLabourers(activeOnly));
    }

    @GetMapping("/{id}")
    public ApiResponse<LabourerResponse> getLabourer(@PathVariable Long id) {
        return ApiResponse.ok(labourService.getLabourer(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<LabourerResponse> createLabourer(@Valid @RequestBody CreateLabourerRequest request) {
        return ApiResponse.ok("Labourer created", labourService.createLabourer(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<LabourerResponse> updateLabourer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLabourerRequest request
    ) {
        return ApiResponse.ok("Labourer updated", labourService.updateLabourer(id, request));
    }

    @PostMapping("/{id}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<LabourAssignmentResponse> assignToProject(
            @PathVariable Long id,
            @Valid @RequestBody AssignLabourRequest request
    ) {
        return ApiResponse.ok("Labourer assigned", labourService.assignToProject(id, request));
    }

    @DeleteMapping("/{id}/assignments/{assignmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAssignment(@PathVariable Long id, @PathVariable Long assignmentId) {
        labourService.removeAssignment(id, assignmentId);
    }

    @GetMapping("/{id}/attendance")
    public ApiResponse<List<AttendanceResponse>> getAttendance(@PathVariable Long id) {
        return ApiResponse.ok(labourService.getAttendance(id));
    }

    @PostMapping("/{id}/attendance")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AttendanceResponse> recordAttendance(
            @PathVariable Long id,
            @Valid @RequestBody RecordAttendanceRequest request
    ) {
        return ApiResponse.ok("Attendance recorded", labourService.recordAttendance(id, request));
    }

    @GetMapping("/{id}/advances")
    public ApiResponse<List<AdvanceResponse>> getAdvances(@PathVariable Long id) {
        return ApiResponse.ok(labourService.getAdvances(id));
    }

    @PostMapping("/{id}/advances")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AdvanceResponse> recordAdvance(
            @PathVariable Long id,
            @Valid @RequestBody RecordAdvanceRequest request
    ) {
        return ApiResponse.ok("Advance recorded", labourService.recordAdvance(id, request));
    }

    @GetMapping("/{id}/payments")
    public ApiResponse<List<PaymentResponse>> getPayments(@PathVariable Long id) {
        return ApiResponse.ok(labourService.getPayments(id));
    }

    @PostMapping("/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PaymentResponse> recordPayment(
            @PathVariable Long id,
            @Valid @RequestBody RecordPaymentRequest request
    ) {
        return ApiResponse.ok("Payment recorded", labourService.recordPayment(id, request));
    }

    @GetMapping("/{id}/settlement")
    public ApiResponse<SettlementResponse> calculateSettlement(@PathVariable Long id) {
        return ApiResponse.ok(labourService.calculateSettlement(id));
    }
}
