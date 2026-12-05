package com.contractoros.modules.labour.entity;

import com.contractoros.common.entity.AuditableEntity;
import com.contractoros.modules.auth.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "labourers")
public class Labourer extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false)
    private String name;

    private String phone;

    private String address;

    @Column(name = "wage_rate", nullable = false)
    private BigDecimal wageRate = BigDecimal.ZERO;

    @ElementCollection
    @CollectionTable(name = "labour_wage_rates", joinColumns = @JoinColumn(name = "labourer_id"))
    @MapKeyColumn(name = "effective_date")
    @Column(name = "daily_rate", nullable = false, precision = 12, scale = 2)
    private Map<LocalDate, BigDecimal> wageHistory = new HashMap<>();

    public void recordWageRate(LocalDate effectiveDate, BigDecimal rate) {
        wageRate = rate;
        wageHistory.put(effectiveDate, rate);
    }

    public BigDecimal rateOn(LocalDate date) {
        return wageHistory.entrySet().stream()
                .filter(entry -> !entry.getKey().isAfter(date))
                .max(Map.Entry.comparingByKey())
                .orElseThrow().getValue();
    }

    private String notes;

    @Column(nullable = false)
    private Boolean active = true;

    public Labourer() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getWageRate() {
        return wageRate;
    }

    public void setWageRate(BigDecimal wageRate) {
        this.wageRate = wageRate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
