package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

@DataJpaTest
@ActiveProfiles("test")
public class MaterialRepositoryTest {
    @Autowired
    PersonRepository personRepository;
    @Autowired
    MaterialRepository materialRepository;
    @Autowired
    EntityManager entityManager;

    private PersonModel createPerson() {
        PersonModel newPerson = new PersonModel();
        newPerson.setName("Carlos");
        newPerson.setAge(20);
        newPerson.setDocument("12345678");
        newPerson.setPassword("12345");
        newPerson.setOcupation("Estagiário");
        return personRepository.save(newPerson);
    }




}
