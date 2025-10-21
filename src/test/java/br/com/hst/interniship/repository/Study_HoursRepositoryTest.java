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
import java.util.Optional;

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
    private Study_HoursRepository studyHoursRepository;

    private PersonModel createPerson() {
        PersonModel person = new PersonModel();
        person.setName("Gustavo");
        person.setDocument("1234567890");
        person.setAge(10);
        person.setOcupation("Junior");
        return personRepository.save(person);
    }

    private MaterialModel createMaterial(PersonModel person) {
        MaterialModel material = new MaterialModel();
        material.setMaterialCode("PY");
        material.setMaterialName("Python");
        material.setSource("Youtube.com");
        material.setIdPerson(person.getIdPerson());
        return materialRepository.save(material);
    }

    private Study_HoursModel createStudyHours(PersonModel person, MaterialModel material, double hours) {
        Study_HoursModel study = new Study_HoursModel();
        study.setPerson(person);
        study.setMaterial(material);
        study.setHours(hours);
        return studyHoursRepository.save(study);
    }

    @Test
    @DisplayName("Deve encontrar horas de estudo por pessoa")
    void findByPerson() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        createStudyHours(person, material, 10.0);

        List<Study_HoursModel> result = studyHoursRepository.findByPerson(person);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getHours()).isEqualTo(10.0);
        assertThat(result.get(0).getPerson().getName()).isEqualTo("Gustavo");
    }

    @Test
    @DisplayName("Deve encontrar horas de estudo por pessoa e material")
    void findByPersonAndMaterial() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        createStudyHours(person, material, 8.0);

        List<Study_HoursModel> result = studyHoursRepository.findByPersonAndMaterial(person, material);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getHours()).isEqualTo(8.0);
        assertThat(result.get(0).getMaterial().getMaterialName()).isEqualTo("Python");
    }

    @Test
    @DisplayName("Deve verificar se existe horas de estudo pelo ID do material")
    void existsByMaterial_IdMaterial() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        createStudyHours(person, material, 5.0);

        boolean exists = studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial());

        assertTrue(exists, "O material existe");
    }

    @Test
    @DisplayName("Deve retornar vazio quando pessoa não possui horas de estudo")
    void findByPerson_NoResults() {
        PersonModel person = createPerson();

        List<Study_HoursModel> result = studyHoursRepository.findByPerson(person);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar vazio quando pessoa e material não possuem horas de estudo")
    void findByPersonAndMaterial_NoResults() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);

        List<Study_HoursModel> result = studyHoursRepository.findByPersonAndMaterial(person, material);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Deve encontrar a primeira hora de estudo pelo material e pessoa")
    void findFirstByPersonAndMaterial() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        createStudyHours(person, material, 7.0);

        Optional<Study_HoursModel> optional = studyHoursRepository.findFirstByPersonAndMaterial(person, material);

        assertThat(optional).isPresent();
        assertThat(optional.get().getHours()).isEqualTo(7.0);
    }
}
