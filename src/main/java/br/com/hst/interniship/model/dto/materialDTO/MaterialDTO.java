package br.com.hst.interniship.model.dto.materialDTO;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public record MaterialDTO(
        Long idMaterial,

        @NotNull(message = "id_person não pode ser nulo")
        Long idPerson,

        @NotBlank(message = "Código do material não pode ser vazio")
        @Size(max = 3, message = "Código do material deve ter no máximo 3 caracteres")
        String materialCode,

        @NotBlank(message = "Nome do material não pode ser vazio")
        @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
        String materialName,

        @NotBlank(message = "Não pode ser vazio")
        String source,

        LocalDate dtStart,
        LocalDate dtEnd
) {
}
