package br.com.hst.interniship.model.dto.materialDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record MaterialDTO(
        Long idMaterial,

        @NotNull(message = "id_person não pode ser nulo")
        Long idPerson,

        @NotBlank(message = "Código do material não pode ser vazio ou nulo")
        @Size(max = 3, message = "Código do material deve ter no máximo 3 caracteres")
        @Schema(description = "Código do Material em 3 caracteres", example = "LUA")
        String materialCode,

        @NotBlank(message = "Nome do material não pode ser nulo ou vazio")
        @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
        @Schema(description = "Nome do material em 50 caracteres", example = "Curso de Linguagem de Programação LUA")
        String materialName,

        @NotBlank(message = "Fonte do Material não pode ser nulo")
        @Schema(description = "Fonte do material", example = "www.cursos-gratuitos.com.br")
        String source,

        @Schema(description = "Data de início do material", example = "2025-07-22")
        @NotNull(message = "Data de início não pode ser nulo")
        LocalDate dtStart,

        @Schema(description = "Data de término do material", example = "2025-08-22")
        @NotNull(message = "Data de término não pode ser nulo")
        LocalDate dtEnd
) {
}
