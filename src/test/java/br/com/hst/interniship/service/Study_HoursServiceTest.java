/*package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.Study_HoursModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

class Study_HoursServiceTest {

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private Study_HoursRepository study_hoursRepository;

    @InjectMocks
    private Study_HoursService study_hoursService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private PersonModel createPerson() {
        PersonModel person = new PersonModel();
        person.setName("Gustavo");
        person.setDocument("1234567890");
        person.setAge(10);
        person.setPassword("123456");
        person.setOcupation("junior");
        person.setIdPerson(1L);
        return person;
    }

    private MaterialModel createMaterial(PersonModel person) {
        MaterialModel material = new MaterialModel();
        material.setMaterialCode("PY");
        material.setMaterialName("Python");
        material.setSource("Youtube.com");
        material.setIdPerson(person.getIdPerson());
        return material;
    }

    private Study_HoursModel createStudyHours(PersonModel person, MaterialModel material) {
        Study_HoursModel study = new Study_HoursModel();
        study.setHours(10.0);
        study.setMaterial(material);
        study.setPerson(person);
        return study;
    }

    @Test
    void dontAddHours_whenPersonNotFound() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.addHours(person.getDocument(), material.getMaterialCode(), 5.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    @Test
    void dontAddHours_whenMaterialNotFound() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.addHours(person.getDocument(), material.getMaterialCode(), 5.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
    }

    @Test
    void addHoursCaseItsOk() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findFirstByPersonAndMaterial(person, material)).thenReturn(List.of());
        when(study_hoursRepository.insertMaterial(any(Study_HoursModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BaseResponse response = study_hoursService.addHours(person.getDocument(), material.getMaterialCode(), 5.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
    }

    @Test
    void deleteByDocumentAndCode_whenPersonOrMaterialNotFound() {
        PersonModel person = createPerson();

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.empty());
        BaseResponse response1 = study_hoursService.deleteByDocumentAndCode(person.getDocument(), "PY");
        assertThat(response1.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode("PY")).thenReturn(Optional.empty());
        BaseResponse response2 = study_hoursService.deleteByDocumentAndCode(person.getDocument(), "PY");
        assertThat(response2.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    void deleteByDocumentAndCode_whenNoHoursFound() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findFirstByPersonAndMaterial(person, material)).thenReturn(List.of());

        BaseResponse response = study_hoursService.deleteByDocumentAndCode(person.getDocument(), material.getMaterialCode());
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_NotFound.getCode());
    }

    @Test
    void deleteByDocumentAndCode_success() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel studyHours = createStudyHours(person, material);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findFirstByPersonAndMaterial(person, material)).thenReturn(List.of(studyHours));

        BaseResponse response = study_hoursService.deleteByDocumentAndCode(person.getDocument(), material.getMaterialCode());
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
    }

    @Test
    void deleteSpecificHours_success() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel studyHours = createStudyHours(person, material);
        studyHours.setHours(5.0);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findFirstByPersonAndMaterial(person, material)).thenReturn(List.of(studyHours));
        when(study_hoursRepository.insertMaterial(any(Study_HoursModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BaseResponse response = study_hoursService.deleteSpecificHours(person.getDocument(), material.getMaterialCode(), 2.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        assertThat(studyHours.getHours()).isEqualTo(3.0);
    }

    @Test
    void deleteSpecificHours_whenHoursExceed() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel studyHours = createStudyHours(person, material);
        studyHours.setHours(3.0);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findFirstByPersonAndMaterial(person, material)).thenReturn(List.of(studyHours));

        BaseResponse response = study_hoursService.deleteSpecificHours(person.getDocument(), material.getMaterialCode(), 5.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }
}*/
