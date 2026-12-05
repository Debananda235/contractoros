package com.contractoros.modules.labour.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.common.exception.ApiException;
import com.contractoros.modules.labour.dto.*;
import com.contractoros.modules.labour.service.LabourService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

    @PutMapping("/{id}/attendance/{attendanceId}")
    public ApiResponse<AttendanceResponse> updateAttendance(
            @PathVariable Long id, @PathVariable Long attendanceId,
            @Valid @RequestBody RecordAttendanceRequest request
    ) {
        return ApiResponse.ok("Attendance updated", labourService.updateAttendance(id, attendanceId, request));
    }

    @DeleteMapping("/{id}/attendance/{attendanceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAttendance(@PathVariable Long id, @PathVariable Long attendanceId) {
        labourService.deleteAttendance(id, attendanceId);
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

    @PutMapping("/{id}/advances/{advanceId}")
    public ApiResponse<AdvanceResponse> updateAdvance(
            @PathVariable Long id, @PathVariable Long advanceId,
            @Valid @RequestBody RecordAdvanceRequest request
    ) {
        return ApiResponse.ok("Advance updated", labourService.updateAdvance(id, advanceId, request));
    }

    @DeleteMapping("/{id}/advances/{advanceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAdvance(@PathVariable Long id, @PathVariable Long advanceId) {
        labourService.deleteAdvance(id, advanceId);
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
    public ApiResponse<SettlementResponse> calculateSettlement(
            @PathVariable Long id, @RequestParam(name = "asOf", required = false) String asOf
    ) {
        return ApiResponse.ok(labourService.calculateSettlement(id, asOf == null ? null : parseCutoff(asOf)));
    }

    @GetMapping("/{id}/hisabs")
    public ApiResponse<List<HisabResponse>> getHisabs(@PathVariable Long id) {
        return ApiResponse.ok(labourService.getHisabs(id));
    }

    @GetMapping("/{id}/hisabs/preview")
    public ApiResponse<HisabResponse> previewHisab(@PathVariable Long id, @RequestParam("through") String through) {
        return ApiResponse.ok(labourService.previewHisab(id, parseCutoff(through)));
    }

    @PostMapping("/{id}/hisabs")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<HisabResponse> confirmHisab(@PathVariable Long id, @Valid @RequestBody ConfirmHisabRequest request) {
        return ApiResponse.ok("Hisab confirmed", labourService.confirmHisab(id, request));
    }

    @GetMapping("/{id}/hisab-corrections")
    public ApiResponse<List<HisabResponse.Correction>> getHisabCorrections(@PathVariable Long id) {
        return ApiResponse.ok(labourService.getOpenHisabCorrections(id));
    }

    @PostMapping("/{id}/hisab-corrections")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<HisabResponse.Correction> recordHisabCorrection(
            @PathVariable Long id, @Valid @RequestBody RecordHisabCorrectionRequest request
    ) {
        return ApiResponse.ok("Hisab correction recorded", labourService.recordHisabCorrection(id, request));
    }

    @DeleteMapping("/{id}/hisab-corrections/{correctionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHisabCorrection(@PathVariable Long id, @PathVariable Long correctionId) {
        labourService.deleteHisabCorrection(id, correctionId);
    }

    private LocalDate parseCutoff(String value) {
        LocalDate date;
        try {
            date = LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            throw new ApiException("Enter a valid settlement date in YYYY-MM-DD format", HttpStatus.BAD_REQUEST);
        }
        if (date.getYear() < 1 || date.getYear() > 9999) {
            throw new ApiException("Settlement date must be between years 0001 and 9999", HttpStatus.BAD_REQUEST);
        }
        return date;
    }
}
