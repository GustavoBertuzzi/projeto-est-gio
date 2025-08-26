package br.com.hst.interniship.service;

import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import br.com.hst.interniship.exception.ResourceNotFoundException;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.repository.PersonRepository;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
public class PersonService {

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PersonService(PersonRepository personRepository, PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<PersonModel> findAll() {
        return personRepository.findAll();
    }

    public PersonModel findById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa com id " + id + " não encontrada."));
    }

    public PersonModel save(PersonModel person) {
        return personRepository.save(person);
    }

    public void deleteById(Long id) {
        if (!personRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pessoa com id " + id + " não encontrada para exclusão.");
        }
        personRepository.deleteById(id);
    }

    public PersonModel getByDocument(String document) {
        return personRepository.findByDocument(document)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa com documento " + document + " não encontrada."));
    }

    public PersonModel update(Long id, PersonModel dadosAtualizados) {
        return personRepository.findById(id).map(personToUpdate -> {
            personToUpdate.setName(dadosAtualizados.getName());
            personToUpdate.setDocument(dadosAtualizados.getDocument());
            personToUpdate.setAge(dadosAtualizados.getAge());
            personToUpdate.setOcupation(dadosAtualizados.getOcupation());

            // Se uma nova senha for fornecida no corpo da requisição, atualiza e criptografa.
            if (dadosAtualizados.getPassword() != null && !dadosAtualizados.getPassword().isEmpty()) {
                personToUpdate.setPassword(passwordEncoder.encode(dadosAtualizados.getPassword()));
            }

            return personRepository.save(personToUpdate);
        }).orElseThrow(() -> new ResourceNotFoundException("Pessoa com id " + id + " não encontrada para atualização."));
    }
}
