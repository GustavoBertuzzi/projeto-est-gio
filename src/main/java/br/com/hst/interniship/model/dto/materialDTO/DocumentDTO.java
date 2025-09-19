package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DocumentDTO(
        @NotBlank(message = "Documento é obrigatório")
        @Size(max = 10, message = "Documento deve ter no máximo 10 caracteres")
        @Schema(description = "Documento único de uma pessoa em no máximo 10 caracteres", example = "1020304050")
        @Valid
        String document

) {}
