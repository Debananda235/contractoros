package com.contractoros.modules.bill.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.bill.dto.BillResponse;
import com.contractoros.modules.bill.dto.CreateBillRequest;
import com.contractoros.modules.bill.entity.BillCategory;
import com.contractoros.modules.bill.service.BillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @GetMapping
    public ApiResponse<List<BillResponse>> getBills(@PathVariable Long projectId) {
        return ApiResponse.ok(billService.getBills(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BillResponse> createBill(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateBillRequest request
    ) {
        return ApiResponse.ok("Bill created", billService.createBill(projectId, request));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BillResponse> uploadBill(
            @PathVariable Long projectId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) String billNumber,
            @RequestParam BillCategory category,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) LocalDate billDate,
            @RequestParam(required = false) String notes
    ) {
        return ApiResponse.ok(
                "Bill uploaded",
                billService.uploadBill(projectId, file, billNumber, category, amount, billDate, notes)
        );
    }
}
