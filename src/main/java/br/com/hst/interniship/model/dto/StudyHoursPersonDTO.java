package br.com.hst.interniship.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyHoursPersonDTO (
        @NotBlank(message = "document não pode ser vazio")
        @Size(max = 30, message = "Person deve ter no máximo 30 caracteres")
        String document
){
}
