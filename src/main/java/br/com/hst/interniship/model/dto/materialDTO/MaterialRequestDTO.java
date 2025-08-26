package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;

public record MaterialRequestDTO(
        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        String requestId,

        @Schema(description = "Instância de uma pessoa")
        DocumentDTO person,

        @Schema(description = "Instância de variáveis obrigatórias de um material", example = "materialCode")
        MaterialInnerDTO material) {
}
