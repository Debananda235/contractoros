package com.contractoros.modules.bill.mapper;

import com.contractoros.modules.bill.dto.BillResponse;
import com.contractoros.modules.bill.entity.Bill;
import org.springframework.stereotype.Component;

@Component
public class BillMapper {

    public BillResponse toResponse(Bill bill) {
        return new BillResponse(
                bill.getId(),
                bill.getProject().getId(),
                bill.getBillNumber(),
                bill.getCategory(),
                bill.getAmount(),
                bill.getBillDate(),
                bill.getNotes(),
                bill.getFileName(),
                bill.getFilePath(),
                bill.getFileType(),
                bill.getCreatedAt()
        );
    }
}
