package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonGetRequestDTO(
        @NotBlank(message = "RequestID is required")
        @Size(max = 32, message = "RequestID must have at most 32 characters")
        String requestID,

        @Valid
        PersonGetDTO person
) {}
