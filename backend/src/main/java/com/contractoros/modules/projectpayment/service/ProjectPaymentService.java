package com.contractoros.modules.projectpayment.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.bill.entity.Bill;
import com.contractoros.modules.bill.repository.BillRepository;
import com.contractoros.modules.labour.entity.PaymentMethod;
import com.contractoros.modules.participant.entity.Person;
import com.contractoros.modules.participant.repository.PersonRepository;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.projectpayment.dto.CreateProjectPaymentRequest;
import com.contractoros.modules.projectpayment.dto.ProjectPaymentResponse;
import com.contractoros.modules.projectpayment.entity.ProjectPayment;
import com.contractoros.modules.projectpayment.mapper.ProjectPaymentMapper;
import com.contractoros.modules.projectpayment.repository.ProjectPaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectPaymentService {

    private final ProjectPaymentRepository paymentRepository;
    private final BillRepository billRepository;
    private final PersonRepository personRepository;
    private final ProjectRepository projectRepository;
    private final ProjectPaymentMapper paymentMapper;
    private final SecurityUtils securityUtils;

    public ProjectPaymentService(
            ProjectPaymentRepository paymentRepository,
            BillRepository billRepository,
            PersonRepository personRepository,
            ProjectRepository projectRepository,
            ProjectPaymentMapper paymentMapper,
            SecurityUtils securityUtils
    ) {
        this.paymentRepository = paymentRepository;
        this.billRepository = billRepository;
        this.personRepository = personRepository;
        this.projectRepository = projectRepository;
        this.paymentMapper = paymentMapper;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public List<ProjectPaymentResponse> getPayments(Long projectId) {
        findOwnedProject(projectId);
        return paymentRepository.findByProjectIdOrderByPaymentDateDescCreatedAtDesc(projectId).stream()
                .map(paymentMapper::toResponse)
                .toList();
    }

    @Transactional
    public ProjectPaymentResponse createPayment(Long projectId, CreateProjectPaymentRequest request) {
        Project project = findOwnedProject(projectId);

        ProjectPayment payment = new ProjectPayment();
        payment.setProject(project);
        payment.setPaymentType(request.getPaymentType());
        payment.setAmount(request.getAmount());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setPaymentMethod(
                request.getPaymentMethod() != null ? request.getPaymentMethod() : PaymentMethod.CASH
        );
        payment.setNotes(request.getNotes());

        if (request.getPersonId() != null) {
            payment.setPerson(findOwnedPerson(request.getPersonId()));
        }

        if (request.getBillId() != null) {
            Bill bill = billRepository.findByIdAndProjectId(request.getBillId(), projectId)
                    .orElseThrow(() -> new ApiException("Bill not found", HttpStatus.NOT_FOUND));
            payment.setBill(bill);
        }

        return paymentMapper.toResponse(paymentRepository.save(payment));
    }

    private Person findOwnedPerson(Long id) {
        User owner = securityUtils.getCurrentUser();
        return personRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Person not found", HttpStatus.NOT_FOUND));
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
