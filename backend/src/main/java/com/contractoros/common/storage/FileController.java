package com.contractoros.common.storage;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.participant.entity.ParticipantType;
import com.contractoros.modules.portal.entity.PortalProfile;
import com.contractoros.modules.portal.entity.PortalType;
import com.contractoros.modules.portal.service.PortalContextService;
import com.contractoros.modules.project.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileStorageService fileStorageService;

    private final ProjectRepository projects;
    private final SecurityUtils security;
    private final PortalContextService portals;

    public FileController(FileStorageService fileStorageService, ProjectRepository projects,
                          SecurityUtils security, PortalContextService portals) {
        this.projects = projects;
        this.security = security;
        this.portals = portals;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/{folder:documents|bills|quotations}/{projectId}/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String folder, @PathVariable Long projectId,
                                             @PathVariable String filename) {
        verifyFileAccess(projectId, folder);
        if (!filename.matches("[0-9a-fA-F-]{36}\\.[a-zA-Z0-9]+")) {
            throw new ApiException("File not found", HttpStatus.NOT_FOUND);
        }
        Resource resource = fileStorageService.load(folder + "/" + projectId + "/" + filename);
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(filename).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }

    private void verifyFileAccess(Long projectId, String folder) {
        if (projects.findByIdAndOwnerId(projectId, security.getCurrentUser().getId()).isPresent()) {
            return;
        }
        PortalProfile profile = portals.requirePortalProfile();
        PortalType type = profile.getPortalType();
        if (type == PortalType.CLIENT && !folder.equals("quotations")) {
            portals.verifyPersonParticipates(profile.getPerson().getId(), projectId, ParticipantType.CLIENT);
        } else if (type == PortalType.ENGINEER && !folder.equals("bills")) {
            portals.verifyPersonParticipates(profile.getPerson().getId(), projectId, ParticipantType.ENGINEER);
        } else {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
    }
}
