package br.com.hst.interniship.service;

import br.com.hst.interniship.exception.ResourceNotFoundException;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PersonService {

    private final PersonRepository repository;

    public PersonService(PersonRepository repository) {
        this.repository = repository;
    }

    public void addPerson(PersonRequestDTO request) {
        Optional<PersonModel> existing = repository.findByDocument(request.person().document());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Pessoa com este documento já existe.");
        }
        PersonModel person = new PersonModel(
                request.person().name(),
                request.person().document(),
                request.person().age(),
                request.person().ocupation()
        );
        repository.save(person);
    }

    public void updatePerson(PersonRequestDTO request) {
        PersonDTO dto = request.person();
        PersonModel person = repository.findByDocument(dto.document())
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada para atualização"));
        person.setName(dto.name());
        person.setAge(dto.age());
        person.setOcupation(dto.ocupation());
        repository.save(person);
    }

    public PersonModel getPerson(String document) {
        return repository.findByDocument(document)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada"));
    }

    public void deletePerson(String document) {
        PersonModel person = repository.findByDocument(document)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada para exclusão"));
        repository.delete(person);
    }
}
