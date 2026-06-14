package com.contractoros.modules.material.mapper;

import com.contractoros.modules.material.dto.MaterialResponse;
import com.contractoros.modules.material.entity.Material;
import org.springframework.stereotype.Component;

@Component
public class MaterialMapper {

    public MaterialResponse toResponse(Material material) {
        Long supplierPersonId = material.getSupplier() != null ? material.getSupplier().getId() : null;
        String supplierName = material.getSupplier() != null ? material.getSupplier().getName() : null;

        return new MaterialResponse(
                material.getId(),
                material.getProject().getId(),
                material.getName(),
                material.getQuantity(),
                material.getUnit(),
                material.getUnitCost(),
                material.getTotalCost(),
                material.getResponsibility(),
                supplierPersonId,
                supplierName,
                material.getNotes(),
                material.getCreatedAt()
        );
    }
}
