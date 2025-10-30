package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialCodeDTO(
        @Size(max = 3, message = "Material code must have at most 3 characters")
        @Schema(description = "Material code in 3 characters", example = "LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "Material code must contain only letters, numbers, underscore, or hyphen")
        String materialCode
) {}
