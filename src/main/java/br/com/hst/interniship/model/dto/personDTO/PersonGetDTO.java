package br.com.hst.interniship.model.dto.personDTO;

public record PersonGetDTO(
        String requestID,
        PersonDTO person
) {}