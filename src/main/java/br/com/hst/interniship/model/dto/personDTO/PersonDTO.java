package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

public record PersonDTO(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 50, message = "Nome deve ter no máximo 50 caracteres")
        String name,

        @NotBlank(message = "Documento é obrigatório")
        @Size(max = 10, message = "Documento deve ter no máximo 10 caracteres")
        String document,

        @NotNull(message = "Idade é obrigatória")
        @Min(value = 1, message = "Idade não pode ser menor que 1")
        @Max(value = 120, message = "Idade não pode ser maior que 120")
        Integer age,

        @NotBlank(message = "Ocupação é obrigatória")
        @Size(max = 50, message = "Ocupação deve ter no máximo 50 caracteres")
        String ocupation
) {}
