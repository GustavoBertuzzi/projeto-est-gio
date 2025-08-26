package br.com.hst.interniship.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudyHoursDTO(

        @NotBlank(message = "Documento é obrigatório")
        @Size(max = 10, message = "Documento deve ter no máximo 10 caracteres")
        @Column(name="document_person", unique = true)
        @Schema(description = "Documento único de uma pessoa em no máximo 10 caracteres", example = "1020304050")
        String document,

        @NotBlank(message = "Código do Material não pode ser vazio ou nulo")
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        String materialCode,

        @NotNull(message = "O campo 'hours' não pode ser nulo")
        @Schema(description = "Quantidade de Horas lançadas a um material", example = "12")
        Double hours

) {}
