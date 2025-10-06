package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record PersonDTO(
        @NotBlank(message = "Documento é obrigatório")
        @Size(max = 32, message = "Documento deve ter no máximo 32 caracteres")
        @Pattern(regexp = "^[0-9]+$", message = "Documento deve conter apenas números")
        String document,

        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 32, message = "Nome deve ter no máximo 32 caracteres")
        String name,

        @NotNull(message = "Idade é obrigatória")
        @Min(value = 1, message = "Idade não pode ser menor que 1")
        @Max(value = 120, message = "Idade não pode ser maior que 120")
        Integer age,

        @NotBlank(message = "Ocupação é obrigatória")
        @Size(max = 32, message = "Ocupação deve ter no máximo 32 caracteres")
        String ocupation,

        LocalDateTime date
) {}
