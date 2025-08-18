package br.com.hst.interniship.model.dto.materialDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

public record MaterialDeleteDTO(

        @JsonProperty("requestID") String requestId,

        @NotBlank(message = "Documento da pessoa é obrigatório")
        @Size(max = 20, message = "Documento deve ter no máximo 20 caracteres")
        String document,

        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        String materialCode

) {}
