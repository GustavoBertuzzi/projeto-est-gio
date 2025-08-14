package br.com.hst.interniship.model.dto.materialDTO;

import java.util.List;

public record MaterialGetResponse(String requestId, List<MaterialDTO> materialDTOList) {
}
