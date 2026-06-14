package com.contractoros.modules.labour.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.labour.dto.*;
import com.contractoros.modules.labour.entity.*;
import com.contractoros.modules.labour.mapper.LabourMapper;
import com.contractoros.modules.labour.repository.*;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class LabourService {

    private final LabourerRepository labourerRepository;
    private final LabourAssignmentRepository assignmentRepository;
    private final LabourAttendanceRepository attendanceRepository;
    private final LabourAdvanceRepository advanceRepository;
    private final LabourPaymentRepository paymentRepository;
    private final ProjectRepository projectRepository;
    private final LabourMapper labourMapper;
    private final SecurityUtils securityUtils;

    public LabourService(
            LabourerRepository labourerRepository,
            LabourAssignmentRepository assignmentRepository,
            LabourAttendanceRepository attendanceRepository,
            LabourAdvanceRepository advanceRepository,
            LabourPaymentRepository paymentRepository,
            ProjectRepository projectRepository,
            LabourMapper labourMapper,
            SecurityUtils securityUtils
    ) {
        this.labourerRepository = labourerRepository;
        this.assignmentRepository = assignmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.advanceRepository = advanceRepository;
        this.paymentRepository = paymentRepository;
        this.projectRepository = projectRepository;
        this.labourMapper = labourMapper;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public List<LabourerResponse> getLabourers(Boolean activeOnly) {
        User owner = securityUtils.getCurrentUser();
        List<Labourer> labourers = Boolean.TRUE.equals(activeOnly)
                ? labourerRepository.findByOwnerIdAndActiveTrueOrderByNameAsc(owner.getId())
                : labourerRepository.findByOwnerIdOrderByNameAsc(owner.getId());

        return labourers.stream()
                .map(l -> labourMapper.toResponse(l, calculateOutstanding(l)))
                .toList();
    }

    @Transactional(readOnly = true)
    public LabourerResponse getLabourer(Long id) {
        Labourer labourer = findOwnedLabourer(id);
        List<LabourAssignmentResponse> assignments = assignmentRepository
                .findByLabourerIdAndActiveTrueOrderByAssignedAtDesc(id)
                .stream()
                .map(labourMapper::toAssignmentResponse)
                .toList();

        return labourMapper.toDetailResponse(labourer, calculateOutstanding(labourer), assignments);
    }

    @Transactional
    public LabourerResponse createLabourer(CreateLabourerRequest request) {
        User owner = securityUtils.getCurrentUser();
        Labourer labourer = new Labourer();
        labourer.setOwner(owner);
        labourer.setName(request.getName());
        labourer.setPhone(request.getPhone());
        labourer.setAddress(request.getAddress());
        labourer.setWageRate(request.getWageRate());
        labourer.setNotes(request.getNotes());
        labourer.setActive(true);

        labourer = labourerRepository.save(labourer);
        return labourMapper.toResponse(labourer, BigDecimal.ZERO);
    }

    @Transactional
    public LabourerResponse updateLabourer(Long id, UpdateLabourerRequest request) {
        Labourer labourer = findOwnedLabourer(id);

        if (request.getName() != null) labourer.setName(request.getName());
        if (request.getPhone() != null) labourer.setPhone(request.getPhone());
        if (request.getAddress() != null) labourer.setAddress(request.getAddress());
        if (request.getWageRate() != null) labourer.setWageRate(request.getWageRate());
        if (request.getNotes() != null) labourer.setNotes(request.getNotes());
        if (request.getActive() != null) labourer.setActive(request.getActive());

        labourer = labourerRepository.save(labourer);
        return labourMapper.toResponse(labourer, calculateOutstanding(labourer));
    }

    @Transactional
    public LabourAssignmentResponse assignToProject(Long labourerId, AssignLabourRequest request) {
        Labourer labourer = findOwnedLabourer(labourerId);
        Project project = findOwnedProject(request.getProjectId());

        if (assignmentRepository.existsByLabourerIdAndProjectId(labourerId, request.getProjectId())) {
            throw new ApiException("Labourer already assigned to this project", HttpStatus.CONFLICT);
        }

        LabourAssignment assignment = new LabourAssignment();
        assignment.setLabourer(labourer);
        assignment.setProject(project);
        assignment.setNotes(request.getNotes());
        assignment.setActive(true);

        return labourMapper.toAssignmentResponse(assignmentRepository.save(assignment));
    }

    @Transactional
    public void removeAssignment(Long labourerId, Long assignmentId) {
        findOwnedLabourer(labourerId);
        LabourAssignment assignment = assignmentRepository.findByIdAndLabourerId(assignmentId, labourerId)
                .orElseThrow(() -> new ApiException("Assignment not found", HttpStatus.NOT_FOUND));
        assignment.setActive(false);
        assignmentRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendance(Long labourerId) {
        findOwnedLabourer(labourerId);
        return attendanceRepository.findByLabourerIdOrderByAttendanceDateDesc(labourerId).stream()
                .map(labourMapper::toAttendanceResponse)
                .toList();
    }

    @Transactional
    public AttendanceResponse recordAttendance(Long labourerId, RecordAttendanceRequest request) {
        Labourer labourer = findOwnedLabourer(labourerId);
        Project project = findOwnedProject(request.getProjectId());

        LabourAttendance attendance = attendanceRepository
                .findByLabourerIdAndProjectIdAndAttendanceDate(labourerId, request.getProjectId(), request.getAttendanceDate())
                .orElse(null);

        if (attendance == null) {
            attendance = new LabourAttendance();
            attendance.setLabourer(labourer);
            attendance.setProject(project);
            attendance.setAttendanceDate(request.getAttendanceDate());
        }

        attendance.setAttendanceType(request.getAttendanceType());
        attendance.setNotes(request.getNotes());

        return labourMapper.toAttendanceResponse(attendanceRepository.save(attendance));
    }

    @Transactional(readOnly = true)
    public List<AdvanceResponse> getAdvances(Long labourerId) {
        findOwnedLabourer(labourerId);
        return advanceRepository.findByLabourerIdOrderByAdvanceDateDesc(labourerId).stream()
                .map(labourMapper::toAdvanceResponse)
                .toList();
    }

    @Transactional
    public AdvanceResponse recordAdvance(Long labourerId, RecordAdvanceRequest request) {
        Labourer labourer = findOwnedLabourer(labourerId);

        LabourAdvance advance = new LabourAdvance();
        advance.setLabourer(labourer);
        advance.setAmount(request.getAmount());
        advance.setAdvanceDate(request.getAdvanceDate());
        advance.setNotes(request.getNotes());

        if (request.getProjectId() != null) {
            advance.setProject(findOwnedProject(request.getProjectId()));
        }

        return labourMapper.toAdvanceResponse(advanceRepository.save(advance));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPayments(Long labourerId) {
        findOwnedLabourer(labourerId);
        return paymentRepository.findByLabourerIdOrderByPaymentDateDesc(labourerId).stream()
                .map(labourMapper::toPaymentResponse)
                .toList();
    }

    @Transactional
    public PaymentResponse recordPayment(Long labourerId, RecordPaymentRequest request) {
        Labourer labourer = findOwnedLabourer(labourerId);

        LabourPayment payment = new LabourPayment();
        payment.setLabourer(labourer);
        payment.setAmount(request.getAmount());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setPaymentMethod(
                request.getPaymentMethod() != null ? request.getPaymentMethod() : PaymentMethod.CASH
        );
        payment.setNotes(request.getNotes());

        if (request.getProjectId() != null) {
            payment.setProject(findOwnedProject(request.getProjectId()));
        }

        return labourMapper.toPaymentResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public SettlementResponse calculateSettlement(Long labourerId) {
        Labourer labourer = findOwnedLabourer(labourerId);
        return buildSettlement(labourer);
    }

    @Transactional(readOnly = true)
    public SettlementResponse calculateSettlementForLabourer(Long labourerId) {
        Labourer labourer = labourerRepository.findById(labourerId)
                .orElseThrow(() -> new ApiException("Labourer not found", HttpStatus.NOT_FOUND));
        return buildSettlement(labourer);
    }

    @Transactional(readOnly = true)
    public List<LabourAssignmentResponse> getAssignmentsForLabourer(Long labourerId) {
        ensureLabourerExists(labourerId);
        return assignmentRepository.findByLabourerIdAndActiveTrueOrderByAssignedAtDesc(labourerId).stream()
                .map(labourMapper::toAssignmentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceForLabourer(Long labourerId) {
        ensureLabourerExists(labourerId);
        return attendanceRepository.findByLabourerIdOrderByAttendanceDateDesc(labourerId).stream()
                .map(labourMapper::toAttendanceResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdvanceResponse> getAdvancesForLabourer(Long labourerId) {
        ensureLabourerExists(labourerId);
        return advanceRepository.findByLabourerIdOrderByAdvanceDateDesc(labourerId).stream()
                .map(labourMapper::toAdvanceResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsForLabourer(Long labourerId) {
        ensureLabourerExists(labourerId);
        return paymentRepository.findByLabourerIdOrderByPaymentDateDesc(labourerId).stream()
                .map(labourMapper::toPaymentResponse)
                .toList();
    }

    private SettlementResponse buildSettlement(Labourer labourer) {
        Long labourerId = labourer.getId();
        List<LabourAttendance> records = attendanceRepository.findByLabourerIdOrderByAttendanceDateDesc(labourerId);

        BigDecimal totalEarnings = BigDecimal.ZERO;
        int fullDays = 0, halfDays = 0, absentDays = 0;

        for (LabourAttendance record : records) {
            totalEarnings = totalEarnings.add(
                    labourMapper.calculateEarned(labourer.getWageRate(), record.getAttendanceType())
            );
            switch (record.getAttendanceType()) {
                case FULL_DAY -> fullDays++;
                case HALF_DAY -> halfDays++;
                case ABSENT -> absentDays++;
            }
        }

        BigDecimal totalAdvances = advanceRepository.sumAmountByLabourerId(labourerId);
        BigDecimal totalPayments = paymentRepository.sumAmountByLabourerId(labourerId);
        BigDecimal outstanding = totalEarnings.subtract(totalAdvances).subtract(totalPayments);

        return new SettlementResponse(
                labourer.getId(),
                labourer.getName(),
                labourer.getWageRate(),
                totalEarnings,
                totalAdvances,
                totalPayments,
                outstanding,
                fullDays,
                halfDays,
                absentDays,
                Instant.now()
        );
    }

    private void ensureLabourerExists(Long labourerId) {
        if (!labourerRepository.existsById(labourerId)) {
            throw new ApiException("Labourer not found", HttpStatus.NOT_FOUND);
        }
    }

    private BigDecimal calculateOutstanding(Labourer labourer) {
        return buildSettlement(labourer).outstandingAmount();
    }

    private Labourer findOwnedLabourer(Long id) {
        User owner = securityUtils.getCurrentUser();
        return labourerRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Labourer not found", HttpStatus.NOT_FOUND));
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
