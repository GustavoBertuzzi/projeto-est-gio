package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentDTO(
        @NotBlank(message = "Document is required")
        @Size(max = 10, message = "Document must have at most 10 characters")
        @Schema(description = "Unique document of a person with a maximum of 10 characters", example = "1020304050")
        @Size(max = 32, message = "Document must have at most 32 characters.")
        String document
) {}
