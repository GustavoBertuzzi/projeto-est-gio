package br.com.hst.interniship.model.dto.materialDTO;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MaterialInnerDTO(
        @NotBlank(message = "Nome do material não pode ser vazio")
        @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
        @Column(name = "material_name")
        String materialName,

        @NotBlank(message = "Código do Material não pode ser vazio ou nulo")
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        String materialCode,

        @NotBlank(message = "Não pode ser vazio")
        @Column(name = "source")
        String source
) {}
