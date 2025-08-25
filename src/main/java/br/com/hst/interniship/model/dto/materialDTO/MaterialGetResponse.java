package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record MaterialGetResponse(
        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        String requestId,

        @Schema(description = "Lista de materiais")
        List<MaterialDTO> materialDTOList) {
}
