package br.com.hst.interniship.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyHoursMaterialDTO (
        @NotBlank(message = "materialCode cannot be blank")
        @Size(max = 3, message = "Material code must have at most 3 characters")
        String materialCode){
}
