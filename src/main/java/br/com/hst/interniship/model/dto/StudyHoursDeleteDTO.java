package br.com.hst.interniship.model.dto;

import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record StudyHoursDeleteDTO(

        @NotNull(message = "Person é obrigatório")
        @Valid
        @Schema(description = "Informações da pessoa")
        StudyHoursPersonDTO person,

        @Valid
        @Schema(description = "Informações do material")
        StudyHoursMaterialCodeDeleteDTO material,

        @Size(max = 32, message = "requestID deve ter no máximo 32 caracteres")
        @Schema(description = "ID único da requisição", example = "REQ-001")
        @NotBlank(message = "requestID não pode ser vazio")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "O requestID só pode conter letras, números, underscore ou hífen")
        @Valid
        String requestID,

        @Min(value = 1, message = "A quantidade de horas a serem removidas deve ser maior que zero")
        @Schema(description = "Quantidade de Horas lançadas a um material", example = "12")
        @Max(value = 9999, message = "Hours deve ter no máximo 9.999 horas")
        Double hours
) {}
