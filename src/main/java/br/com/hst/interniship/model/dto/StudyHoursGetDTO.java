package br.com.hst.interniship.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudyHoursGetDTO (
        @NotNull(message = "The field 'requestID' cannot be null")
        @Schema(description = "Unique ID of the request", example = "REQ-001")
        @Size(max = 32, message = "requestID must have at most 32 characters")
        String requestID,

        @NotNull(message = "Person is required")
        @Valid
        @Schema(description = "Information of the person")
        StudyHoursPersonDTO person,

        @NotNull(message = "Material is required")
        @Valid
        @Schema(description = "Information of the material")
        StudyHoursMaterialDTO material
){
}
