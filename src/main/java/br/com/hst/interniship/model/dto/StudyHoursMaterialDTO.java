package br.com.hst.interniship.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyHoursMaterialDTO (
        @NotBlank(message = "materialCode não pode ser vazio")
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        String materialCode){
}
