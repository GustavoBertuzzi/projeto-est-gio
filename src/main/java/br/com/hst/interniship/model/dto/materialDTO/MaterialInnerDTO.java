package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialInnerDTO(

        @NotBlank(message = "Nome do material não pode ser vazio ou nulo")
        @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
        @Schema(description = "Nome do material em 50 caracteres", example = "Curso de Linguagem de Programação LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$")
        String materialName,

        @NotBlank(message = "Código do Material não pode ser vazio ou nulo")
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$")
        String materialCode,

        @NotBlank(message = "Fonte do Material não pode ser nulo ou vazio")
        @Schema(description = "Fonte do material", example = "www.cursos-gratuitos.com.br")
        String source
) {}
