package br.com.hst.interniship.model.dto.personDTO;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record PersonDTO(
        @NotBlank(message = "Document is required")
        @Size(max = 32, message = "Document must have at most 32 characters")
        @Pattern(regexp = "^[0-9]+$", message = "Document must contain only numbers")
        String document,

        @NotBlank(message = "Name is required")
        @Size(max = 32, message = "Name must have at most 32 characters")
        @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Name must contain only letters")
        String name,

        @NotNull(message = "Age is required")
        @Min(value = 1, message = "Age cannot be less than 1")
        @Max(value = 120, message = "Age cannot be greater than 120")
        Integer age,

        @NotBlank(message = "Occupation is required")
        @Size(max = 32, message = "Occupation must have at most 32 characters")
        String ocupation,

        @Nullable
        LocalDateTime dt_last_update
) {}
