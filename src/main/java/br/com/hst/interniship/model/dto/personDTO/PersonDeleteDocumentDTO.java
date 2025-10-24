package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record PersonDeleteDocumentDTO(
        @NotBlank(message = "Document is required")
        @Size(max = 32, message = "Document must have at most 32 characters")
        @Pattern(regexp = "^[0-9]+$", message = "Document must contain only numbers")
        String document
) {}
