package com.contractoros.modules.quotation.dto;

import com.contractoros.modules.quotation.entity.QuotationStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateQuotationStatusRequest {

    @NotNull
    private QuotationStatus status;

    public QuotationStatus getStatus() {
        return status;
    }

    public void setStatus(QuotationStatus status) {
        this.status = status;
    }
}
