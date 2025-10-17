package br.com.hst.interniship.model.dto.materialDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialDeleteDTO(

        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        @NotBlank(message = "requestId não pode ser vazio ou nulo")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "O requestId só pode conter letras, números, underscore ou hífen")
        @Size(max = 32, message = "O Documento deve ter no máximo 32 caracteres.")
        @Valid
        String requestId,

        @Schema(description = "Instância de uma pessoa")
        @NotNull(message = "Person não pode ser nulo")
        @Valid
        DocumentDTO person,

        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        MaterialCodeDTO materialCode

) {}
