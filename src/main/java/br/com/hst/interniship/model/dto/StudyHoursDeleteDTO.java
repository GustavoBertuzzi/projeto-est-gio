package br.com.hst.interniship.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record StudyHoursDeleteDTO(

        @NotNull(message = "Person is required")
        @Valid
        @Schema(description = "Information of the person")
        StudyHoursPersonDTO person,

        @Valid
        @Schema(description = "Information of the material")
        StudyHoursMaterialCodeDeleteDTO material,

        @Size(max = 32, message = "requestID must have at most 32 characters")
        @Schema(description = "Unique ID of the request", example = "REQ-001")
        @NotBlank(message = "requestID cannot be empty")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "requestID can only contain letters, numbers, underscore, or hyphen")
        @Valid
        String requestID,

        @Min(value = 1, message = "The number of hours to remove must be greater than zero")
        @Schema(description = "Number of hours logged for a material", example = "12")
        @Max(value = 9999, message = "Hours must be at most 9,999")
        Double hours
) {}
