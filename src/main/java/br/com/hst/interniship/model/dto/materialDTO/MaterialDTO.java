package br.com.hst.interniship.model.dto.materialDTO;

import java.time.LocalDate;

public record MaterialDTO(Long idMaterial, Long idPerson, String materialCode, String materialName, String source, LocalDate dtStart, LocalDate dtEnd) {
}
