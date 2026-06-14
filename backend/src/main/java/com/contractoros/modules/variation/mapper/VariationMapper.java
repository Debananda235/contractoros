package com.contractoros.modules.variation.mapper;

import com.contractoros.modules.variation.dto.VariationResponse;
import com.contractoros.modules.variation.entity.ProjectVariation;
import org.springframework.stereotype.Component;

@Component
public class VariationMapper {

    public VariationResponse toResponse(ProjectVariation variation) {
        return new VariationResponse(
                variation.getId(),
                variation.getProject().getId(),
                variation.getVariationType(),
                variation.getTitle(),
                variation.getDescription(),
                variation.getAmount(),
                variation.getEffectiveDate(),
                variation.getNotes(),
                variation.getCreatedAt()
        );
    }
}
