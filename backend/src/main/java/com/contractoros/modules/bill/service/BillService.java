package com.contractoros.modules.bill.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.common.storage.FileStorageService;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.bill.dto.BillResponse;
import com.contractoros.modules.bill.dto.CreateBillRequest;
import com.contractoros.modules.bill.entity.Bill;
import com.contractoros.modules.bill.entity.BillCategory;
import com.contractoros.modules.bill.mapper.BillMapper;
import com.contractoros.modules.bill.repository.BillRepository;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class BillService {

    private final BillRepository billRepository;
    private final ProjectRepository projectRepository;
    private final BillMapper billMapper;
    private final FileStorageService fileStorageService;
    private final SecurityUtils securityUtils;

    public BillService(
            BillRepository billRepository,
            ProjectRepository projectRepository,
            BillMapper billMapper,
            FileStorageService fileStorageService,
            SecurityUtils securityUtils
    ) {
        this.billRepository = billRepository;
        this.projectRepository = projectRepository;
        this.billMapper = billMapper;
        this.fileStorageService = fileStorageService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getBills(Long projectId) {
        findOwnedProject(projectId);
        return billRepository.findByProjectIdOrderByBillDateDescCreatedAtDesc(projectId).stream()
                .map(billMapper::toResponse)
                .toList();
    }

    @Transactional
    public BillResponse createBill(Long projectId, CreateBillRequest request) {
        Project project = findOwnedProject(projectId);

        Bill bill = new Bill();
        bill.setProject(project);
        bill.setBillNumber(request.getBillNumber());
        bill.setCategory(request.getCategory());
        bill.setAmount(request.getAmount());
        bill.setBillDate(request.getBillDate());
        bill.setNotes(request.getNotes());

        return billMapper.toResponse(billRepository.save(bill));
    }

    @Transactional
    public BillResponse uploadBill(
            Long projectId,
            MultipartFile file,
            String billNumber,
            BillCategory category,
            BigDecimal amount,
            LocalDate billDate,
            String notes
    ) {
        Project project = findOwnedProject(projectId);

        if (category == null) {
            throw new ApiException("Bill category is required", HttpStatus.BAD_REQUEST);
        }
        if (amount == null) {
            throw new ApiException("Bill amount is required", HttpStatus.BAD_REQUEST);
        }

        FileStorageService.StoredFile storedFile = fileStorageService.store(file, "bills/" + projectId);

        Bill bill = new Bill();
        bill.setProject(project);
        bill.setBillNumber(billNumber);
        bill.setCategory(category);
        bill.setAmount(amount);
        bill.setBillDate(billDate != null ? billDate : LocalDate.now());
        bill.setNotes(notes);
        bill.setFileName(storedFile.originalName());
        bill.setFilePath(storedFile.relativePath());
        bill.setFileType(storedFile.contentType());

        return billMapper.toResponse(billRepository.save(bill));
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
