package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonGetRequestDTO(
        @NotBlank(message = "RequestID é obrigatório")
        @Size(max = 32, message = "RequestID deve ter no máximo 32 caracteres")
        String requestID,

        @Valid
        PersonGetDTO person
) {}