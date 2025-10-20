package br.com.hst.interniship.model.dto.personDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record PersonRequestDTO(
        @NotBlank(message = "RequestID é obrigatório")
        @Size(max = 32, message = "RequestID deve ter no máximo 32 caracteres")
        String requestID,

    @NotNull(message = "Person é obrigatório")
    @Valid
    PersonDTO person
) {
    public String document() {
        return person != null ? person.document() : null;
    }
}
