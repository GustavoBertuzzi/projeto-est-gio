package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialInnerDTO(

        @NotBlank(message = "Material name cannot be empty or null")
        @Size(max = 50, message = "Material name must have at most 50 characters")
        @Schema(description = "Material name in 50 characters", example = "LUA Programming Language Course")
        @Size(max = 32, message = "Material name must have at most 32 characters.")
        String materialName,

        @NotBlank(message = "Material code cannot be empty or null")
        @Size(max = 3, message = "Material code must have at most 3 characters")
        @Schema(description = "Material code in 3 characters", example = "LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "Material code must contain only letters, numbers, underscore, or hyphen")
        String materialCode,

        @NotBlank(message = "Material source cannot be null or empty")
        @Schema(description = "Source of the material", example = "www.cursos-gratuitos.com.br")
        String source
) {}
