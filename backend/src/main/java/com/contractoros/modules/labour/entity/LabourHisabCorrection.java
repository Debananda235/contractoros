package com.contractoros.modules.labour.entity;

import com.contractoros.modules.labour.dto.HisabResponse;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "labour_hisab_corrections")
public class LabourHisabCorrection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "labourer_id", nullable = false)
    private Labourer labourer;

    private LocalDate workDate;
    private LocalDate appliedOn;
    private BigDecimal amount;
    private String reason;

    protected LabourHisabCorrection() {}

    public LabourHisabCorrection(Labourer labourer, LocalDate workDate, LocalDate appliedOn, BigDecimal amount, String reason) {
        this.labourer = labourer;
        this.workDate = workDate;
        this.appliedOn = appliedOn;
        this.amount = amount;
        this.reason = reason;
    }

    public LocalDate getAppliedOn() { return appliedOn; }

    public HisabResponse.Correction toResponse() {
        return new HisabResponse.Correction(id, workDate, appliedOn, amount, reason);
    }
}
