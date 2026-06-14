package com.contractoros.modules.portal.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.modules.labour.dto.*;
import com.contractoros.modules.labour.entity.Labourer;
import com.contractoros.modules.labour.repository.LabourerRepository;
import com.contractoros.modules.labour.service.LabourService;
import com.contractoros.modules.labour.repository.LabourAssignmentRepository;
import com.contractoros.modules.portal.dto.LabourDashboardResponse;
import com.contractoros.modules.portal.entity.PortalProfile;
import com.contractoros.modules.portal.entity.PortalType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LabourPortalService {

    private final PortalContextService portalContextService;
    private final LabourService labourService;
    private final LabourerRepository labourerRepository;
    private final LabourAssignmentRepository assignmentRepository;

    public LabourPortalService(
            PortalContextService portalContextService,
            LabourService labourService,
            LabourerRepository labourerRepository,
            LabourAssignmentRepository assignmentRepository
    ) {
        this.portalContextService = portalContextService;
        this.labourService = labourService;
        this.labourerRepository = labourerRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public LabourDashboardResponse getDashboard() {
        Long labourerId = requireLabourerId();
        Labourer labourer = findLabourer(labourerId);
        SettlementResponse settlement = labourService.calculateSettlementForLabourer(labourerId);
        int assignedCount = (int) assignmentRepository.countByLabourerIdAndActiveTrue(labourerId);

        return new LabourDashboardResponse(
                labourer.getName(),
                labourer.getWageRate(),
                settlement.outstandingAmount(),
                assignedCount
        );
    }

    @Transactional(readOnly = true)
    public List<LabourAssignmentResponse> getAssignments() {
        return labourService.getAssignmentsForLabourer(requireLabourerId());
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendance() {
        return labourService.getAttendanceForLabourer(requireLabourerId());
    }

    @Transactional(readOnly = true)
    public List<AdvanceResponse> getAdvances() {
        return labourService.getAdvancesForLabourer(requireLabourerId());
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPayments() {
        return labourService.getPaymentsForLabourer(requireLabourerId());
    }

    @Transactional(readOnly = true)
    public SettlementResponse getSettlement() {
        return labourService.calculateSettlementForLabourer(requireLabourerId());
    }

    private Long requireLabourerId() {
        PortalProfile profile = portalContextService.requirePortalType(PortalType.LABOUR);
        if (profile.getLabourer() == null) {
            throw new ApiException("Labour portal profile is incomplete", HttpStatus.FORBIDDEN);
        }
        return profile.getLabourer().getId();
    }

    private Labourer findLabourer(Long labourerId) {
        return labourerRepository.findById(labourerId)
                .orElseThrow(() -> new ApiException("Labourer not found", HttpStatus.NOT_FOUND));
    }
}
