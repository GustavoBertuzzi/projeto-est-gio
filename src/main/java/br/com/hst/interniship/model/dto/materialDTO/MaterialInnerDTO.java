package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MaterialInnerDTO(

        @NotBlank(message = "Nome do material não pode ser vazio")
        @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
        @Column(name = "material_name")
        @Schema(description = "Nome do material em 50 caracteres", example = "Curso de Linguagem de Programação LUA")
        String materialName,

        @NotBlank(message = "Código do Material não pode ser vazio ou nulo")
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        String materialCode,

        @NotBlank(message = "Não pode ser vazio")
        @Column(name = "source")
        @Schema(description = "Fonte do material", example = "www.cursos-gratuitos.com.br")
        String source
) {}
