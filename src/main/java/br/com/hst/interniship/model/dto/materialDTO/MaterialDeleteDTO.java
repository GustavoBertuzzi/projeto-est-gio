package br.com.hst.interniship.model.dto.materialDTO;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MaterialDeleteDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 50, message = "Nome deve ter no máximo 50 caracteres")
        @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Nome deve ter apenas letras")
        @Column(name="login", unique = true)
        String login,

        @NotBlank(message = "Código do Material não pode ser vazio ou nulo")
        @Size(max = 3, message = "Código do Material deve ter no máximo 3 caracteres")
        String materialCode


) {}
