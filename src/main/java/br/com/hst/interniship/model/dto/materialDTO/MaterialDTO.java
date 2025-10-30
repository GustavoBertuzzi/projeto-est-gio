package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record MaterialDTO(
        Long idMaterial,

        @NotNull(message = "id_person cannot be null")
        Long idPerson,

        @NotBlank(message = "Material code cannot be empty or null")
        @Size(max = 3, message = "Material code must have at most 3 characters")
        @Schema(description = "Material code in 3 characters", example = "LUA")
        String materialCode,

        @NotBlank(message = "Material name cannot be null or empty")
        @Size(max = 50, message = "Material name must have at most 50 characters")
        @Schema(description = "Material name in 50 characters", example = "LUA Programming Language Course")
        String materialName,

        @NotBlank(message = "Material source cannot be null")
        @Schema(description = "Source of the material", example = "www.cursos-gratuitos.com.br")
        String source,

        @Schema(description = "Material start date", example = "2025-07-22")
        @NotNull(message = "Start date cannot be null")
        LocalDate dtStart,

        @Schema(description = "Material end date", example = "2025-08-22")
        @NotNull(message = "End date cannot be null")
        LocalDate dtEnd
) {
}
