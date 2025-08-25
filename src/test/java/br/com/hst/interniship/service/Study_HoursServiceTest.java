package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.Study_HoursModel;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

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

    PersonModel createPerson (){
        PersonModel person = new PersonModel();
        person.setName("Gustavo");
        person.setDocument("1234567890");
        person.setAge(10);
        person.setPassword("123456");
        person.setOcupation("junior");
        return person;
    }

    MaterialModel createMaterial(PersonModel person){
        MaterialModel material = new MaterialModel();
        material.setMaterialCode("PY");
        material.setMaterialName("Python");
        material.setSource("Youtube.com");
        material.setIdPerson(person.getIdPerson());
        return material;
    }

    Study_HoursModel createStudyHours(PersonModel person, MaterialModel material){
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
        Study_HoursModel hours = createStudyHours(person, material);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.addHours(person.getDocument(), material.getMaterialCode(), hours.getHours());

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    @Test
    void dontAddHours_whenMaterialNotFound() {

        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel hours = createStudyHours(person, material);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.addHours(person.getDocument(), material.getMaterialCode(), hours.getHours());

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
    }

    @Test
    void addHoursCaseItsOk() {

        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel hours = createStudyHours(person, material);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.save(any(Study_HoursModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BaseResponse response = study_hoursService.addHours(person.getDocument(), material.getMaterialCode(), hours.getHours());

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        assertThat(response.getReturnDescription()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getDescription());
    }

    @Test
    void deleteByDocumentAndCode_whenPersonNotFound() {
        PersonModel person = createPerson();

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.deleteByDocumentAndCode(person.getDocument(), "PY");

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    @Test
    void deleteByDocumentAndCode_whenMaterialNotFound() {
        PersonModel person = createPerson();

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode("PY")).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.deleteByDocumentAndCode(person.getDocument(), "PY");

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
    }

    @Test
    void deleteByDocumentAndCode_whenNoHoursFound() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findByPersonAndMaterial(person, material)).thenReturn(List.of());

        BaseResponse response = study_hoursService.deleteByDocumentAndCode(person.getDocument(), material.getMaterialCode());

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_StillRelated.getCode());
    }

    @Test
    void deleteByDocumentAndCode_success() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel hours = createStudyHours(person, material);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findByPersonAndMaterial(person, material)).thenReturn(List.of(hours));

        BaseResponse response = study_hoursService.deleteByDocumentAndCode(person.getDocument(), material.getMaterialCode());

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
    }

    @Test
    void deleteSpecificHours_whenInvalidHoursValue() {
        BaseResponse response = study_hoursService.deleteSpecificHours("1234567890", "PY", 0.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    void deleteSpecificHours_whenPersonNotFound() {
        when(personRepository.findByDocument("1234567890")).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.deleteSpecificHours("1234567890", "PY", 2.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    @Test
    void deleteSpecificHours_whenMaterialNotFound() {
        PersonModel person = createPerson();

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode("PY")).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.deleteSpecificHours(person.getDocument(), "PY", 2.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
    }

    @Test
    void deleteSpecificHours_whenNoRecordsFound() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findByPersonAndMaterial(person, material)).thenReturn(List.of());

        BaseResponse response = study_hoursService.deleteSpecificHours(person.getDocument(), material.getMaterialCode(), 2.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_StillRelated.getCode());
    }

    @Test
    void deleteSpecificHours_success() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
        Study_HoursModel hours = createStudyHours(person, material);
        hours.setHours(5.0);

        when(personRepository.findByDocument(person.getDocument())).thenReturn(Optional.of(person));
        when(materialRepository.findByMaterialCode(material.getMaterialCode())).thenReturn(Optional.of(material));
        when(study_hoursRepository.findByPersonAndMaterial(person, material)).thenReturn(List.of(hours));

        BaseResponse response = study_hoursService.deleteSpecificHours(person.getDocument(), material.getMaterialCode(), 2.0);

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
    }

    @Test
    void update_whenNotFound() {
        when(study_hoursRepository.findById(1L)).thenReturn(Optional.empty());

        BaseResponse response = study_hoursService.update(1L, new Study_HoursModel());

        assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_StillRelated.getCode());
    }

    public BaseResponse save(MaterialModel material) {
        if (materialRepository.existsByMaterialCodeAndIdPerson(material.getMaterialCode(), material.getIdPerson())) {
            return new BaseResponse(
                    null,
                    OperationCode.MATERIAL_AlreadyExists.getCode(),
                    OperationCode.MATERIAL_AlreadyExists.getDescription(),
                    null,
                    OperationCode.MATERIAL_AlreadyExists.getHttpStatus()
            );
        }

        MaterialModel saved = materialRepository.save(material);

        return new BaseResponse(
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                null,
                saved,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus()
                );
    }




}