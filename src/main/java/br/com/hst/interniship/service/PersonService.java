package br.com.hst.interniship.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.repository.PersonRepository;

import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

@Service
public class PersonService {

    @Autowired
    private PersonRepository personRepository;

    public List<PersonModel> findAll() {
        return personRepository.findAll();
    }

    public Optional<PersonModel> findById(Long id) {
        return personRepository.findById(id);
    }

    public PersonModel save(PersonModel person) {return personRepository.save(person);}

    public void deleteById(Long id) {
        personRepository.deleteById(id);
    }

    public UserDetails get(String document) {
        return personRepository.findByDocument(document);
    }

    public PersonModel update(Long id, PersonModel dadosAtualizados){
        return personRepository.findById(id).map(personModel -> {
            personModel.setDocument(dadosAtualizados.getDocument());
            personModel.setOcupation(dadosAtualizados.getOcupation());

            return personRepository.save(personModel);
        }).orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

}
