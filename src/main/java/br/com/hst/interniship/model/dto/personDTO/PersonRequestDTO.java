package br.com.hst.interniship.model.dto.personDTO;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record PersonRequestDTO(
        @NotBlank(message = "requestID é obrigatório")
        @JsonAlias({"requestId"})
        String requestID,
        @Valid PersonDTO person
) {}
