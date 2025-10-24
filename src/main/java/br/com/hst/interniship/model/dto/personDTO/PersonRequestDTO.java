package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record PersonRequestDTO(
        @NotBlank(message = "RequestID is required")
        @Size(max = 32, message = "RequestID must have at most 32 characters")
        String requestID,

        @NotNull(message = "Person is required")
        @Valid
        PersonDTO person
) {}
