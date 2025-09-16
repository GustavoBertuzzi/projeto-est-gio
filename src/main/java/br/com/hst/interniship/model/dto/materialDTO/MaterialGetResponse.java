package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record MaterialGetResponse(
        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        @NotBlank(message = "requestId não pode ser vazio")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "O requestId só pode conter letras, números, underscore ou hífen")
        String requestId,

        @Size(max = 20, message = "Documento deve ter no máximo 20 caracteres")
        @Schema(description = "Documento único de uma pessoa em no máximo 10 caracteres", example = "1020304050")
        String document,

        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$")
        String materialCode
) {}
