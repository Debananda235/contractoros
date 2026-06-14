package com.contractoros.modules.material.dto;

import com.contractoros.modules.material.entity.MaterialResponsibility;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class CreateMaterialRequest {

    @NotBlank
    private String name;

    private BigDecimal quantity;

    private String unit;

    private BigDecimal unitCost;

    private BigDecimal totalCost;

    private MaterialResponsibility responsibility = MaterialResponsibility.CONTRACTOR;

    private Long supplierPersonId;

    private String notes;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public MaterialResponsibility getResponsibility() {
        return responsibility;
    }

    public void setResponsibility(MaterialResponsibility responsibility) {
        this.responsibility = responsibility;
    }

    public Long getSupplierPersonId() {
        return supplierPersonId;
    }

    public void setSupplierPersonId(Long supplierPersonId) {
        this.supplierPersonId = supplierPersonId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
