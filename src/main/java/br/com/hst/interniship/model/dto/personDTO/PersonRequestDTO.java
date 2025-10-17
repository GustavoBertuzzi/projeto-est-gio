package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record PersonRequestDTO(
        @NotBlank(message = "RequestID é obrigatório")
        String requestID,

        @Valid
        PersonDTO person
) {}
