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
import java.util.Objects;

@Service
public class LabourService {

    private final LabourerRepository labourerRepository;
    private final LabourAssignmentRepository assignmentRepository;
    private final LabourAttendanceRepository attendanceRepository;
    private final LabourAdvanceRepository advanceRepository;
    private final LabourPaymentRepository paymentRepository;
    private final LabourHisabRepository hisabRepository;
    private final LabourHisabCorrectionRepository correctionRepository;
    private final ProjectRepository projectRepository;
    private final LabourMapper labourMapper;
    private final SecurityUtils securityUtils;

    public LabourService(
            LabourerRepository labourerRepository,
            LabourAssignmentRepository assignmentRepository,
            LabourAttendanceRepository attendanceRepository,
            LabourAdvanceRepository advanceRepository,
            LabourPaymentRepository paymentRepository,
            LabourHisabRepository hisabRepository,
            LabourHisabCorrectionRepository correctionRepository,
            ProjectRepository projectRepository,
            LabourMapper labourMapper,
            SecurityUtils securityUtils
    ) {
        this.labourerRepository = labourerRepository;
        this.assignmentRepository = assignmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.advanceRepository = advanceRepository;
        this.paymentRepository = paymentRepository;
        this.hisabRepository = hisabRepository;
        this.correctionRepository = correctionRepository;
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
        labourer.recordWageRate(LocalDate.of(1, 1, 1), request.getWageRate());
        labourer.setNotes(request.getNotes());
        labourer.setActive(true);

        labourer = labourerRepository.save(labourer);
        return labourMapper.toResponse(labourer, BigDecimal.ZERO);
    }

    @Transactional
    public LabourerResponse updateLabourer(Long id, UpdateLabourerRequest request) {
        Labourer labourer = lockOwnedLabourer(id);

        if (request.getName() != null) labourer.setName(request.getName());
        if (request.getPhone() != null) labourer.setPhone(request.getPhone());
        if (request.getAddress() != null) labourer.setAddress(request.getAddress());
        if (request.getWageRate() != null && request.getWageRate().compareTo(labourer.getWageRate()) != 0) {
            labourer.recordWageRate(LocalDate.now(), request.getWageRate());
        }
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
        Labourer labourer = lockOwnedLabourer(labourerId);
        Project project = attendanceProject(request);
        AttendanceType type = request.getAttendanceType();
        LocalDate date = request.getAttendanceDate();
        requireOpenDates(labourerId, date);
        List<LabourAttendance> records = attendanceRepository.findByLabourerIdAndAttendanceDate(labourerId, date);
        LabourAttendance attendance;

        if (project == null) {
            if (records.size() > 1 || records.stream().anyMatch(record ->
                    record.getAttendanceType() != type && record.getAttendanceType() != AttendanceType.ABSENT)) {
                throw new ApiException("Attendance is already recorded for this date. Edit the existing entry.", HttpStatus.CONFLICT);
            }
            attendance = records.isEmpty() ? null : records.getFirst();
        } else {
            if (records.stream().anyMatch(record -> record.getAttendanceType() == AttendanceType.PAID_DAY)) {
                throw new ApiException("A paid day is already recorded for this date. Edit the existing entry.", HttpStatus.CONFLICT);
            }
            attendance = records.stream()
                    .filter(record -> record.getProject() == null || record.getProject().getId().equals(project.getId()))
                    .findFirst().orElse(null);
        }

        if (attendance == null) {
            attendance = new LabourAttendance();
            attendance.setLabourer(labourer);
        }
        return saveAttendance(labourer, attendance, project, request);
    }

    @Transactional
    public AttendanceResponse updateAttendance(Long labourerId, Long attendanceId, RecordAttendanceRequest request) {
        Labourer labourer = lockOwnedLabourer(labourerId);
        LabourAttendance attendance = findAttendance(labourerId, attendanceId);
        requireOpenDates(labourerId, attendance.getAttendanceDate(), request.getAttendanceDate());
        Project project = attendanceProject(request);
        boolean conflict = attendanceRepository.findByLabourerIdAndAttendanceDate(labourerId, request.getAttendanceDate())
                .stream().filter(record -> !record.getId().equals(attendanceId))
                .anyMatch(record -> project == null || record.getProject() == null
                        || record.getProject().getId().equals(project.getId()));
        if (conflict) {
            throw new ApiException("This change conflicts with another attendance record for that date", HttpStatus.CONFLICT);
        }
        return saveAttendance(labourer, attendance, project, request);
    }

    @Transactional
    public void deleteAttendance(Long labourerId, Long attendanceId) {
        lockOwnedLabourer(labourerId);
        LabourAttendance attendance = findAttendance(labourerId, attendanceId);
        requireOpenDates(labourerId, attendance.getAttendanceDate());
        attendanceRepository.delete(attendance);
    }

    private LabourAttendance findAttendance(Long labourerId, Long attendanceId) {
        return attendanceRepository.findByIdAndLabourerId(attendanceId, labourerId)
                .orElseThrow(() -> new ApiException("Attendance record not found", HttpStatus.NOT_FOUND));
    }

    private Project attendanceProject(RecordAttendanceRequest request) {
        if (!request.getAttendanceType().requiresSite()) {
            return null;
        }
        if (request.getProjectId() == null) {
            throw new ApiException("Choose a site for a full or half day", HttpStatus.BAD_REQUEST);
        }
        return findOwnedProject(request.getProjectId());
    }

    private AttendanceResponse saveAttendance(Labourer labourer, LabourAttendance attendance, Project project,
                                              RecordAttendanceRequest request) {
        LocalDate date = request.getAttendanceDate();
        if (!date.equals(attendance.getAttendanceDate())) {
            attendance.setAttendanceDate(date);
            attendance.setDailyRate(labourer.rateOn(date));
        }
        attendance.setProject(project);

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
        Labourer labourer = lockOwnedLabourer(labourerId);
        LabourAdvance advance = new LabourAdvance();
        if (request.getRequestId() != null) {
            String requestId = request.getRequestId().toString();
            var existing = advanceRepository.findByLabourerIdAndRequestId(labourerId, requestId);
            if (existing.isPresent()) {
                return labourMapper.toAdvanceResponse(existing.get());
            }
            advance.setRequestId(requestId);
        }
        requireOpenDates(labourerId, request.getAdvanceDate());
        advance.setLabourer(labourer);
        return saveAdvance(advance, request);
    }

    @Transactional
    public AdvanceResponse updateAdvance(Long labourerId, Long advanceId, RecordAdvanceRequest request) {
        LabourAdvance advance = findOwnedAdvanceForUpdate(labourerId, advanceId);
        requireOpenDates(labourerId, advance.getAdvanceDate(), request.getAdvanceDate());
        return saveAdvance(advance, request);
    }

    @Transactional
    public void deleteAdvance(Long labourerId, Long advanceId) {
        LabourAdvance advance = findOwnedAdvanceForUpdate(labourerId, advanceId);
        requireOpenDates(labourerId, advance.getAdvanceDate());
        advanceRepository.delete(advance);
    }

    private LabourAdvance findOwnedAdvanceForUpdate(Long labourerId, Long advanceId) {
        lockOwnedLabourer(labourerId);
        return advanceRepository.findByIdAndLabourerId(advanceId, labourerId)
                .orElseThrow(() -> new ApiException("Advance not found", HttpStatus.NOT_FOUND));
    }

    private AdvanceResponse saveAdvance(LabourAdvance advance, RecordAdvanceRequest request) {
        advance.setProject(request.getProjectId() == null ? null : findOwnedProject(request.getProjectId()));
        advance.setAmount(request.getAmount());
        advance.setAdvanceDate(request.getAdvanceDate());
        advance.setNotes(request.getNotes());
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
        Labourer labourer = lockOwnedLabourer(labourerId);
        requireOpenDates(labourerId, request.getPaymentDate());
        Project project = request.getProjectId() == null ? null : findOwnedProject(request.getProjectId());
        LabourPayment payment = savePayment(labourer, request.getAmount(), request.getPaymentDate(),
                request.getPaymentMethod(), request.getNotes(), project);
        return labourMapper.toPaymentResponse(payment);
    }

    private LabourPayment savePayment(Labourer labourer, BigDecimal amount, LocalDate date,
                                      PaymentMethod method, String notes, Project project) {
        LabourPayment payment = new LabourPayment();
        payment.setLabourer(labourer);
        payment.setAmount(amount);
        payment.setPaymentDate(date);
        payment.setPaymentMethod(method == null ? PaymentMethod.CASH : method);
        payment.setNotes(notes);
        payment.setProject(project);
        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public SettlementResponse calculateSettlement(Long labourerId, LocalDate asOf) {
        return buildSettlement(findOwnedLabourer(labourerId), asOf);
    }

    @Transactional(readOnly = true)
    public SettlementResponse calculateSettlementForLabourer(Long labourerId) {
        Labourer labourer = labourerRepository.findById(labourerId)
                .orElseThrow(() -> new ApiException("Labourer not found", HttpStatus.NOT_FOUND));
        return buildSettlement(labourer, null);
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

    private SettlementResponse buildSettlement(Labourer labourer, LocalDate asOf) {
        Long id = labourer.getId();
        List<LabourAttendance> records = asOf == null
                ? attendanceRepository.findByLabourerIdOrderByAttendanceDateDesc(id)
                : attendanceRepository.findByLabourerIdAndAttendanceDateLessThanEqual(id, asOf);
        return summarize(labourer, asOf, records, advanceRepository.sumAmountByLabourerId(id, null, asOf),
                paymentRepository.sumAmountByLabourerId(id, asOf), correctionRepository.sumThrough(id, asOf),
                BigDecimal.ZERO);
    }

    private SettlementResponse summarize(Labourer labourer, LocalDate asOf, List<LabourAttendance> records,
                                         BigDecimal totalAdvances, BigDecimal totalPayments,
                                         BigDecimal totalCorrections, BigDecimal openingBalance) {

        BigDecimal totalEarnings = BigDecimal.ZERO;
        int fullDays = 0, halfDays = 0, absentDays = 0, paidDays = 0;

        for (LabourAttendance record : records) {
            totalEarnings = totalEarnings.add(
                    labourMapper.calculateEarned(record.getDailyRate(), record.getAttendanceType())
            );
            switch (record.getAttendanceType()) {
                case FULL_DAY -> fullDays++;
                case HALF_DAY -> halfDays++;
                case ABSENT -> absentDays++;
                case PAID_DAY -> paidDays++;
            }
        }

        BigDecimal outstanding = openingBalance.add(totalEarnings).add(totalCorrections)
                .subtract(totalAdvances).subtract(totalPayments);

        return new SettlementResponse(
                labourer.getId(),
                labourer.getName(),
                asOf == null ? labourer.getWageRate() : labourer.rateOn(asOf),
                totalEarnings,
                totalAdvances,
                totalPayments,
                outstanding,
                fullDays,
                halfDays,
                absentDays,
                paidDays,
                Instant.now(),
                asOf,
                totalCorrections
        );
    }

    @Transactional(readOnly = true)
    public List<HisabResponse> getHisabs(Long labourerId) {
        findOwnedLabourer(labourerId);
        var corrections = getCorrections(labourerId);
        return hisabRepository.findByLabourerIdOrderByThroughDateDesc(labourerId).stream()
                .map(hisab -> hisab.toResponse(correctionsInPeriod(corrections, hisab.getStartsOn(), hisab.getThroughDate())))
                .toList();
    }

    @Transactional(readOnly = true)
    public HisabResponse previewHisab(Long labourerId, LocalDate through) {
        Labourer labourer = findOwnedLabourer(labourerId);
        return buildHisab(labourer, latestHisab(labourerId), through);
    }

    @Transactional
    public HisabResponse confirmHisab(Long labourerId, ConfirmHisabRequest request) {
        Labourer labourer = lockOwnedLabourer(labourerId);
        HisabResponse preview = buildHisab(labourer, latestHisab(labourerId), request.through());
        BigDecimal due = preview.settlement().outstandingAmount();
        if (!Objects.equals(preview.previousHisabId(), request.previousHisabId())
                || due.compareTo(request.expectedAmountDue()) != 0) {
            throw new ApiException("The Hisab changed. Calculate it again before confirming.", HttpStatus.CONFLICT);
        }
        BigDecimal paid = request.paidAmount();
        if (paid.compareTo(due.max(BigDecimal.ZERO)) > 0) {
            throw new ApiException("Amount paid cannot exceed the amount due.", HttpStatus.BAD_REQUEST);
        }
        LabourPayment payment = null;
        if (paid.signum() > 0) {
            LocalDate paymentDate = request.paymentDate();
            if (paymentDate == null || paymentDate.isBefore(request.through()) || paymentDate.isAfter(LocalDate.now())) {
                throw new ApiException("Use a payment date between the Hisab cutoff and today.", HttpStatus.BAD_REQUEST);
            }
            payment = savePayment(labourer, paid, paymentDate, request.paymentMethod(),
                    "Hisab through " + request.through(), null);
        }
        return hisabRepository.save(new LabourHisab(labourer, preview, payment)).toResponse(preview.corrections());
    }

    private HisabResponse buildHisab(Labourer labourer, LabourHisab previous, LocalDate through) {
        if (through.getYear() < 1 || through.isAfter(LocalDate.now())) {
            throw new ApiException("Choose a valid Hisab cutoff on or before today.", HttpStatus.BAD_REQUEST);
        }
        LocalDate startsOn = previous == null ? null : previous.getThroughDate().plusDays(1);
        if (startsOn != null && through.isBefore(startsOn)) {
            throw new ApiException("This date is already covered by a confirmed Hisab.", HttpStatus.CONFLICT);
        }
        Long id = labourer.getId();
        var records = startsOn == null
                ? attendanceRepository.findByLabourerIdAndAttendanceDateLessThanEqual(id, through)
                : attendanceRepository.findByLabourerIdAndAttendanceDateBetweenOrderByAttendanceDateDesc(id, startsOn, through);
        var corrections = correctionsInPeriod(getCorrections(id), startsOn, through);
        BigDecimal totalCorrections = corrections.stream().map(HisabResponse.Correction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal opening = previous == null ? BigDecimal.ZERO : previous.getRemainingBalance();
        // Payments attached to a confirmed Hisab are already reflected in its closing balance.
        var settlement = summarize(labourer, through, records,
                advanceRepository.sumAmountByLabourerId(id, startsOn, through),
                paymentRepository.sumForHisab(id, startsOn, through), totalCorrections, opening);
        return new HisabResponse(null, previous == null ? null : previous.getId(), startsOn, settlement,
                opening, corrections, BigDecimal.ZERO, null, settlement.outstandingAmount());
    }

    @Transactional(readOnly = true)
    public List<HisabResponse.Correction> getOpenHisabCorrections(Long labourerId) {
        findOwnedLabourer(labourerId);
        LabourHisab previous = latestHisab(labourerId);
        return previous == null ? List.of() : getCorrections(labourerId).stream()
                .filter(correction -> correction.appliedOn().isAfter(previous.getThroughDate()))
                .toList();
    }

    @Transactional
    public HisabResponse.Correction recordHisabCorrection(Long labourerId, RecordHisabCorrectionRequest request) {
        Labourer labourer = lockOwnedLabourer(labourerId);
        LabourHisab previous = latestHisab(labourerId);
        if (previous == null || request.workDate().isAfter(previous.getThroughDate())
                || request.workDate().getYear() < 1) {
            throw new ApiException("Choose a missed work date covered by a confirmed Hisab.", HttpStatus.BAD_REQUEST);
        }
        if (!request.appliedOn().isAfter(previous.getThroughDate()) || request.appliedOn().isAfter(LocalDate.now())) {
            throw new ApiException("Apply the correction on a date in the open period through today.", HttpStatus.BAD_REQUEST);
        }
        if (correctionRepository.existsByLabourerIdAndWorkDate(labourerId, request.workDate())) {
            throw new ApiException("A correction is already recorded for this work date.", HttpStatus.CONFLICT);
        }
        return correctionRepository.save(new LabourHisabCorrection(labourer, request.workDate(),
                request.appliedOn(), request.amount(), request.reason().trim())).toResponse();
    }

    @Transactional
    public void deleteHisabCorrection(Long labourerId, Long correctionId) {
        lockOwnedLabourer(labourerId);
        LabourHisabCorrection correction = correctionRepository.findByIdAndLabourerId(correctionId, labourerId)
                .orElseThrow(() -> new ApiException("Hisab correction not found", HttpStatus.NOT_FOUND));
        requireOpenDates(labourerId, correction.getAppliedOn());
        correctionRepository.delete(correction);
    }

    private List<HisabResponse.Correction> getCorrections(Long labourerId) {
        return correctionRepository.findByLabourerIdOrderByAppliedOnAscIdAsc(labourerId).stream()
                .map(LabourHisabCorrection::toResponse)
                .toList();
    }

    private List<HisabResponse.Correction> correctionsInPeriod(List<HisabResponse.Correction> corrections,
                                                               LocalDate startsOn, LocalDate through) {
        return corrections.stream()
                .filter(correction -> (startsOn == null || !correction.appliedOn().isBefore(startsOn))
                        && !correction.appliedOn().isAfter(through))
                .toList();
    }

    private LabourHisab latestHisab(Long labourerId) {
        return hisabRepository.findFirstByLabourerIdOrderByThroughDateDesc(labourerId).orElse(null);
    }

    private void requireOpenDates(Long labourerId, LocalDate... dates) {
        LabourHisab previous = latestHisab(labourerId);
        if (previous == null) return;
        for (LocalDate date : dates) {
            if (!date.isAfter(previous.getThroughDate())) {
                throw new ApiException("Hisab is confirmed through " + previous.getThroughDate()
                        + ". Record any correction in the open period.", HttpStatus.CONFLICT);
            }
        }
    }

    private void ensureLabourerExists(Long labourerId) {
        if (!labourerRepository.existsById(labourerId)) {
            throw new ApiException("Labourer not found", HttpStatus.NOT_FOUND);
        }
    }

    private BigDecimal calculateOutstanding(Labourer labourer) {
        return buildSettlement(labourer, null).outstandingAmount();
    }

    private Labourer findOwnedLabourer(Long id) {
        User owner = securityUtils.getCurrentUser();
        return labourerRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Labourer not found", HttpStatus.NOT_FOUND));
    }

    private Labourer lockOwnedLabourer(Long id) {
        return labourerRepository.findLockedByIdAndOwnerId(id, securityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ApiException("Labourer not found", HttpStatus.NOT_FOUND));
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
