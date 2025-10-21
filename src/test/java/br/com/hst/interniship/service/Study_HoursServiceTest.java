package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.*;
import br.com.hst.interniship.model.dto.*;
import br.com.hst.interniship.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.core.Authentication;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Rollback
class Study_HoursServiceTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private Study_HoursRepository studyHoursRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private Study_HoursService service;

    @Autowired
    private AccessRepository accessRepository;

    private PersonModel person;
    private MaterialModel material;

    @BeforeEach
    void setup() {
        person = createPerson();
        material = createMaterial(person);

        AccessModel access = new AccessModel();
        access.setRequestID("REQ-001");
        access.setLogin("usuarioTeste");
        access.setPassword("123");
        accessRepository.save(access);

        Authentication authentication = new Authentication() {
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return Collections.emptyList();
            }

            public Object getCredentials() {
                return access.getPassword();
            }

            public Object getDetails() {
                return null;
            }

            public Object getPrincipal() {
                return access;
            }

            public boolean isAuthenticated() {
                return true;
            }

            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException { }

            public String getName() {
                return access.getLogin();
            }
        };

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    PersonModel createPerson(){
        PersonModel person = new PersonModel();
        person.setName("Gustavo");
        person.setDocument("0987654321");
        person.setAge(10);
        person.setOcupation("junior");
        return personRepository.save(person);
    }

    MaterialModel createMaterial(PersonModel personModel) {
        MaterialModel materialModel = new MaterialModel();
        materialModel.setMaterialName("Curso Avançado em Linguagem LUA");
        materialModel.setMaterialCode("LUA");
        materialModel.setSource("www.lualearn.com.br/home");
        materialModel.setIdPerson(personModel.getIdPerson());
        return materialRepository.save(materialModel);
    }

    @Test
    @DisplayName("Deve retornar sucesso ao buscar material pelo código existente")
    void findByMaterialCode_existingCode_returnsSuccess() {
        Optional<MaterialModel> response = materialRepository.findByMaterialCode(material.getMaterialCode());
        assertThat(response.isPresent()).isTrue();
        assertThat(response.get().getMaterialName()).isEqualTo("Curso Avançado em Linguagem LUA");
    }

    @Test
    @DisplayName("Deve lançar horas com sucesso")
    void deveLancarHoras_ComSucesso() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 5.0);
        BaseResponse response = service.addHours(dto);
        assertEquals(OperationCode.SUCCESSFUL_Operation.getCode(), response.getOperationCode());
        assertEquals("Operation Successful", response.getReturnDescription());
        var registros = studyHoursRepository.findAll();
        assertThat(registros).hasSize(1);
        assertThat(registros.get(0).getHours()).isEqualTo(5.0);
    }

    @Test
    @DisplayName("Deve somar horas quando já existem lançamentos")
    void deveSomarHoras_QuandoJaExistemLancamentos() {
        Study_HoursModel existente = new Study_HoursModel();
        existente.setPerson(person);
        existente.setMaterial(material);
        existente.setHours(5.0);
        entityManager.persist(existente);
        entityManager.flush();

        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 3.0);
        BaseResponse response = service.addHours(dto);
        assertEquals(OperationCode.SUCCESSFUL_Operation.getCode(), response.getOperationCode());
        assertEquals("Operation Successful", response.getReturnDescription());
        Study_HoursModel atualizado = studyHoursRepository.findAll().get(0);
        assertThat(atualizado.getHours()).isEqualTo(8.0);
    }

    @Test
    @DisplayName("Deve retornar erro quando a soma de horas excede o limite permitido")
    void deveRetornarErro_QuandoSomarHorasExcedeLimite() {
        Study_HoursModel existente = new Study_HoursModel();
        existente.setPerson(person);
        existente.setMaterial(material);
        existente.setHours(10000.0);
        entityManager.persist(existente);
        entityManager.flush();

        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 500.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_MAX_RANGE.getCode());
        assertThat(response.getReturnDescription()).isEqualTo(OperationCode.HOURS_MAX_RANGE.getDescription());
    }

    @Test
    @DisplayName("Deve retornar erro quando documento é null")
    void deveRetornarErro_DocumentNull() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(null), new StudyHoursMaterialDTO("MAT"), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando documento é vazio")
    void deveRetornarErro_DocumentVazio() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(""), new StudyHoursMaterialDTO("MAT"), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando documento tem tamanho inválido")
    void deveRetornarErro_DocumentTamanhoInvalido() {
        String doc = "A".repeat(33);
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(doc), new StudyHoursMaterialDTO("MAT"), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando documento está errado")
    void deveRetornarErro_DocumentEstaErrado() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO("1inubf2u1034"), new StudyHoursMaterialDTO("MAT"), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando materialCode tem tamanho inválido")
    void deveRetornarErro_MaterialCodeTamanhoInvalido() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO("LONGCODE"), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando requestID tem tamanho inválido")
    void deveRetornarErro_RequestIdTamanhoInvalido() {
        String req = "R".repeat(33);
        StudyHoursAddDTO dto = new StudyHoursAddDTO(req, new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando horas é null")
    void deveRetornarErro_HorasNull() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), null);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando horas é maior que 9999")
    void deveRetornarErro_HorasMaiorQueLimite() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 10000.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_MAX_RANGE.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando horas é menor que 1")
    void deveRetornarErro_HorasMenorQueUm() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 0.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando horas é negativa")
    void deveRetornarErro_HorasNegativa() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), -5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando requestID é nulo")
    void deveRetornarErro_RequestIdNulo() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO(null, new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando requestID é vazio")
    void deveRetornarErro_RequestIdVazio() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando material não existe")
    void deveRetornarErro_MaterialNaoExiste() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO("IVL"), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
    }

    @Test
    @DisplayName("Deve retornar erro quando pessoa não existe")
    void deveRetornarErro_PessoaNaoExiste() {
        StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO("0000000000"), new StudyHoursMaterialDTO(material.getMaterialCode()), 5.0);
        BaseResponse response = service.addHours(dto);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }
}
