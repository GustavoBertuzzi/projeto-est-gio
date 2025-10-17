package br.com.hst.interniship.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudyHoursGetDTO (
        @NotNull(message = "O campo 'requestID' não pode ser nulo")
        @Schema(description = "ID único da requisição", example = "REQ-001")
        @Size(max = 32, message = "requestID deve ter no máximo 32 caracteres")
        String requestID,

        @NotNull(message = "Person é obrigatório")
        @Valid
        @Schema(description = "Informações da pessoa")
        StudyHoursPersonDTO person,

        @NotNull(message = "Material é obrigatório")
        @Valid
        @Schema(description = "Informações do material")
        StudyHoursMaterialDTO material
){
}
