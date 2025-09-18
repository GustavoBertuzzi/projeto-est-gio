package br.com.hst.interniship.model.dto;

import jakarta.validation.constraints.NotBlank;

public record StudyHoursMaterialDTO (
        @NotBlank(message = "materialCode não pode ser vazio")
        String materialCode){
}
