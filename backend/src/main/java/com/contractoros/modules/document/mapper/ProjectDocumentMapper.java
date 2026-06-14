package com.contractoros.modules.document.mapper;

import com.contractoros.modules.document.dto.ProjectDocumentResponse;
import com.contractoros.modules.document.entity.ProjectDocument;
import org.springframework.stereotype.Component;

@Component
public class ProjectDocumentMapper {

    public ProjectDocumentResponse toResponse(ProjectDocument document) {
        return new ProjectDocumentResponse(
                document.getId(),
                document.getProject().getId(),
                document.getDocType(),
                document.getTitle(),
                document.getFileName(),
                document.getFilePath(),
                document.getFileType(),
                document.getCategory(),
                document.getNotes(),
                document.getCreatedAt()
        );
    }
}
