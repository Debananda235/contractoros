package com.contractoros.modules.projectpayment.mapper;

import com.contractoros.modules.projectpayment.dto.ProjectPaymentResponse;
import com.contractoros.modules.projectpayment.entity.ProjectPayment;
import org.springframework.stereotype.Component;

@Component
public class ProjectPaymentMapper {

    public ProjectPaymentResponse toResponse(ProjectPayment payment) {
        Long personId = payment.getPerson() != null ? payment.getPerson().getId() : null;
        String personName = payment.getPerson() != null ? payment.getPerson().getName() : null;
        Long billId = payment.getBill() != null ? payment.getBill().getId() : null;
        String billNumber = payment.getBill() != null ? payment.getBill().getBillNumber() : null;

        return new ProjectPaymentResponse(
                payment.getId(),
                payment.getProject().getId(),
                payment.getPaymentType(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getPaymentMethod(),
                personId,
                personName,
                billId,
                billNumber,
                payment.getNotes(),
                payment.getCreatedAt()
        );
    }
}
