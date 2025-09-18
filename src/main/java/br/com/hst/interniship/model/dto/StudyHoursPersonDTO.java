package br.com.hst.interniship.model.dto;

import jakarta.validation.constraints.NotBlank;

public record StudyHoursPersonDTO (
        @NotBlank(message = "document não pode ser vazio")
        String document
){
}
