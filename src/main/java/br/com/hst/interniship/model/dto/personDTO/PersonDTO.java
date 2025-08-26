package br.com.hst.interniship.model.dto.personDTO;

public record PersonDTO(
        String name,
        String password,
        String document,
        int age,
        String ocupation) {
}
