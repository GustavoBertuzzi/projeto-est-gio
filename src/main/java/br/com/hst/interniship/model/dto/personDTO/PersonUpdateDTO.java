package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.constraints.NotBlank;


public record PersonUpdateDTO(
        PersonDTO person,

        @NotBlank(message = "requestID é obrigatório")
        String requestId
) {}