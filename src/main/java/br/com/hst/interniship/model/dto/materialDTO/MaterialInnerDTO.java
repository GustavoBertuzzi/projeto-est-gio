package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialInnerDTO(

        @NotBlank(message = "Nome do material não pode ser vazio ou nulo")
        @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
        @Schema(description = "Nome do material em 50 caracteres", example = "Curso de Linguagem de Programação LUA")
        @Size(max = 32, message = "O Nome do Material deve ter no máximo 32 caracteres.")
        String materialName,

        @NotBlank(message = "Código do Material não pode ser vazio ou nulo")
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "Código do Material deve conter apenas letras, números, underscore ou hífen")
        String materialCode,

        @NotBlank(message = "Fonte do Material não pode ser nulo ou vazio")
        @Schema(description = "Fonte do material", example = "www.cursos-gratuitos.com.br")
        String source
) {}
