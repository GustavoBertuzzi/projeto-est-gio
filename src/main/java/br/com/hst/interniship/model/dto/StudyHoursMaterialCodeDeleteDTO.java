package br.com.hst.interniship.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudyHoursMaterialCodeDeleteDTO (
        @Size(max = 3, message = "Material code must have at most 3 characters")
        @Schema(description = "Material code in 3 characters", example = "LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$")
        String materialCode
) {
}
