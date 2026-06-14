package com.contractoros.modules.document.dto;

import com.contractoros.modules.document.entity.DocumentType;
import jakarta.validation.constraints.NotNull;

public class CreateDocumentRequest {

    @NotNull
    private DocumentType docType = DocumentType.DOCUMENT;

    private String title;

    private String category;

    private String notes;

    public DocumentType getDocType() {
        return docType;
    }

    public void setDocType(DocumentType docType) {
        this.docType = docType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
