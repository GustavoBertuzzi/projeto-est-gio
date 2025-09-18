package br.com.hst.interniship.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudyHoursMaterialCodeDeleteDTO (
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$")
        String materialCode
) {
}
