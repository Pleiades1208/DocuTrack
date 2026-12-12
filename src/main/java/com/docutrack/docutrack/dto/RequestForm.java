package com.docutrack.docutrack.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RequestForm {

    @NotNull(message = "Please choose a document")
    private Long documentTypeId;

    @NotNull(message = "Enter the number of copies")
    @Min(value = 1, message = "At least 1 copy")
    @Max(value = 10, message = "Maximum of 10 copies per request")
    private Integer copies = 1;

    @NotBlank(message = "Purpose is required")
    @Size(max = 255, message = "Purpose must be 255 characters or fewer")
    private String purpose;

    public Long getDocumentTypeId() { return documentTypeId; }
    public void setDocumentTypeId(Long documentTypeId) { this.documentTypeId = documentTypeId; }
    public Integer getCopies() { return copies; }
    public void setCopies(Integer copies) { this.copies = copies; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}