package br.com.hst.interniship.model.dto;

import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudyHoursDTO(

        @Schema(description = "ID único da requisição", example = "REQ-001")
        String requestID,

        @NotNull(message = "Person é obrigatório")
        @Valid
        @Schema(description = "Informações da pessoa")
        StudyHoursPersonDTO person,

        @NotNull(message = "Material é obrigatório")
        @Valid
        @Schema(description = "Informações do material")
        StudyHoursMaterialDTO material,

        @NotNull(message = "O campo 'hours' não pode ser nulo")
        @Min(value = 1, message = "A quantidade de horas deve ser maior que zero")
        @Schema(description = "Quantidade de Horas lançadas a um material", example = "12")
        Double hours

) {}
