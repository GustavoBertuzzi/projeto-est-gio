package br.com.hst.interniship.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyHoursPersonDTO (
        @NotBlank(message = "document cannot be blank")
        @Size(max = 30, message = "Person must have at most 30 characters")
        String document
){
}
