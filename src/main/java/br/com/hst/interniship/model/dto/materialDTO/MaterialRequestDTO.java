package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record MaterialRequestDTO(
        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        @NotBlank(message = "requestId não pode ser vazio")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "O requestId só pode conter letras, números, underscore ou hífen")
        @Valid
        String requestId,

        @Schema(description = "Instância de uma pessoa")
        @NotNull(message = "Documento não pode ser nulo")
        @Valid
        DocumentDTO person,

        @Schema(description = "Instância de variáveis obrigatórias de um material", example = "materialCode")
        @NotNull(message = "Material não pode ser nulo")
        @Valid
        MaterialInnerDTO material) {
}
