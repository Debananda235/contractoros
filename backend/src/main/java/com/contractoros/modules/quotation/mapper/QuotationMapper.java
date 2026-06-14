package com.contractoros.modules.quotation.mapper;

import com.contractoros.modules.quotation.dto.QuotationResponse;
import com.contractoros.modules.quotation.entity.Quotation;
import org.springframework.stereotype.Component;

@Component
public class QuotationMapper {

    public QuotationResponse toResponse(Quotation quotation) {
        Long parentId = quotation.getParentQuotation() != null
                ? quotation.getParentQuotation().getId()
                : null;

        return new QuotationResponse(
                quotation.getId(),
                quotation.getProject().getId(),
                quotation.getVersion(),
                quotation.getQuotationDate(),
                quotation.getStatus(),
                quotation.getAmount(),
                quotation.getRemarks(),
                quotation.getSource(),
                parentId,
                quotation.getFileName(),
                quotation.getFilePath(),
                quotation.getFileType(),
                quotation.getCreatedAt(),
                quotation.getUpdatedAt()
        );
    }
}
