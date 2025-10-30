package br.com.hst.interniship.model.dto.materialDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialDeleteDTO(

        @Schema(description = "Request ID present in material requests", example = "Java-010 or null")
        @NotBlank(message = "requestID cannot be empty or null")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "requestID can only contain letters, numbers, underscore, or hyphen")
        @Size(max = 32, message = "Document must have at most 32 characters.")
        @Valid
        String requestID,

        @Schema(description = "Instance of a person")
        @NotNull(message = "Person cannot be null")
        @Valid
        DocumentDTO person,

        @Schema(description = "Material code in 3 characters", example = "LUA")
        MaterialCodeDTO materialCode

) {}
