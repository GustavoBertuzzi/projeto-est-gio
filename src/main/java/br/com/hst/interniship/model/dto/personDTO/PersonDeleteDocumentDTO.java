package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record PersonDeleteDocumentDTO(
        @NotBlank(message = "Documento é obrigatório")
        @Size(max = 32, message = "Documento deve ter no máximo 32 caracteres")
        @Pattern(regexp = "^[0-9]+$", message = "Documento deve conter apenas números")
        String document
) {}