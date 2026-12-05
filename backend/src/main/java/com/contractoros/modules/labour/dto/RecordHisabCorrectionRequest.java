package com.contractoros.modules.labour.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordHisabCorrectionRequest(
        @NotNull LocalDate workDate,
        @NotNull LocalDate appliedOn,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotBlank @Size(max = 500) String reason
) {}
