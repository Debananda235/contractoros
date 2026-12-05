package com.contractoros.modules.labour.entity;

import com.contractoros.modules.labour.dto.HisabResponse;
import com.contractoros.modules.labour.dto.SettlementResponse;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "labour_hisabs")
public class LabourHisab {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "labourer_id", nullable = false)
    private Labourer labourer;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private LabourPayment payment;

    @Column(name = "previous_hisab_id")
    private Long previousHisabId;

    private LocalDate startsOn;
    private LocalDate throughDate;
    private Instant confirmedAt;
    private BigDecimal openingBalance;

    @Column(name = "wage_rate")
    private BigDecimal wageRate;

    @Column(name = "attendance_earnings")
    private BigDecimal totalAttendanceEarnings;

    @Column(name = "total_advances")
    private BigDecimal totalAdvances;

    @Column(name = "total_payments")
    private BigDecimal totalPayments;

    @Column(name = "total_corrections")
    private BigDecimal totalCorrections;

    @Column(name = "amount_due")
    private BigDecimal outstandingAmount;

    @Column(name = "full_days")
    private int totalFullDays;

    @Column(name = "half_days")
    private int totalHalfDays;

    @Column(name = "absent_days")
    private int totalAbsentDays;

    @Column(name = "paid_days")
    private int totalPaidDays;

    protected LabourHisab() {}

    public LabourHisab(Labourer labourer, HisabResponse preview, LabourPayment payment) {
        this.labourer = labourer;
        this.payment = payment;
        this.previousHisabId = preview.previousHisabId();
        this.startsOn = preview.startsOn();
        this.openingBalance = preview.openingBalance();
        SettlementResponse settlement = preview.settlement();
        this.throughDate = settlement.asOf();
        this.confirmedAt = settlement.calculatedAt();
        this.wageRate = settlement.wageRate();
        this.totalAttendanceEarnings = settlement.totalAttendanceEarnings();
        this.totalAdvances = settlement.totalAdvances();
        this.totalPayments = settlement.totalPayments();
        this.totalCorrections = settlement.totalCorrections();
        this.outstandingAmount = settlement.outstandingAmount();
        this.totalFullDays = settlement.totalFullDays();
        this.totalHalfDays = settlement.totalHalfDays();
        this.totalAbsentDays = settlement.totalAbsentDays();
        this.totalPaidDays = settlement.totalPaidDays();
    }

    public Long getId() { return id; }

    public LocalDate getThroughDate() { return throughDate; }

    public LocalDate getStartsOn() { return startsOn; }

    public BigDecimal getRemainingBalance() {
        return outstandingAmount.subtract(paidAmount());
    }

    private BigDecimal paidAmount() {
        return payment == null ? BigDecimal.ZERO : payment.getAmount();
    }

    public HisabResponse toResponse(List<HisabResponse.Correction> corrections) {
        var settlement = new SettlementResponse(labourer.getId(), labourer.getName(), wageRate,
                totalAttendanceEarnings, totalAdvances, totalPayments, outstandingAmount,
                totalFullDays, totalHalfDays, totalAbsentDays, totalPaidDays, confirmedAt, throughDate, totalCorrections);
        return new HisabResponse(id, previousHisabId, startsOn, settlement, openingBalance, corrections,
                paidAmount(), payment == null ? null : payment.getPaymentDate(), getRemainingBalance());
    }
}
