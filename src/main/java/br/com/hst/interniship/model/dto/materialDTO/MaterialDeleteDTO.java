package br.com.hst.interniship.model.dto.materialDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

public record MaterialDeleteDTO(

        @JsonProperty("requestID")
        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        @NotNull
        @NotBlank
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "O requestId só pode conter letras, números, underscore ou hífen")
        String requestId,

        @NotBlank(message = "Documento da pessoa é obrigatório")
        @Size(max = 20, message = "Documento deve ter no máximo 20 caracteres")
        @NotNull(message = "Documento não pode ser nulo")
        @Schema(description = "Documento único de uma pessoa em no máximo 10 caracteres", example = "1020304050")
        String document,

        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        String materialCode

) {}
