package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.Study_HoursModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;


@DataJpaTest
@ActiveProfiles("test")
class Study_HoursRepositoryTest {

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private Study_HoursRepository study_hoursRepository;

    PersonModel createPerson (){
        PersonModel person = new PersonModel();
        person.setName("Gustavo");
        person.setDocument("1234567890");
        person.setAge(10);
        //person.setPassword("123456");
        person.setOcupation("junior");
        return personRepository.save(person);
    }

    MaterialModel createMaterial(PersonModel person){
        MaterialModel material = new MaterialModel();
        material.setMaterialCode("PY");
        material.setMaterialName("Python");
        material.setSource("Youtube.com");
        material.setIdPerson(person.getIdPerson());
        return materialRepository.save(material);
    }

    Study_HoursModel createStudyHours(PersonModel person, MaterialModel material){
        Study_HoursModel study = new Study_HoursModel();
        study.setHours(10.0);
        study.setMaterial(material);
        study.setPerson(person);
        return study_hoursRepository.save(study);
    }

    @Test
    void findByPerson() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel study = createStudyHours(person, material);
        List<Study_HoursModel> result = study_hoursRepository.findByPerson(person);

        System.out.println(material);
        System.out.println(person);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getHours()).isEqualTo(10.0);
    }

    @Test
    void findByPersonAndMaterial() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel study = createStudyHours(person, material);

        List<Study_HoursModel> result = study_hoursRepository.findByPersonAndMaterial(person, material);

        System.out.println(material);
        System.out.println(person);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getHours()).isEqualTo(10.0);
    }

    @Test
    void existsByMaterial_IdMaterial() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel study = createStudyHours(person, material);

        boolean result = study_hoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial());

        assertTrue(result, "O material existe");
        System.out.println("O material existe");
    }
}