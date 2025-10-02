package br.com.hst.interniship.model.dto.materialDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialDeleteDTO(

        @JsonProperty("requestID")
        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        @NotBlank(message = "requestId não pode ser vazio ou nulo")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "O requestId só pode conter letras, números, underscore ou hífen")
        String requestId,

        @Schema(description = "Instância de uma pessoa")
        @NotNull(message = "Person não pode ser nulo")
        DocumentDTO person,

        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        MaterialCodeDTO materialCode

) {}
