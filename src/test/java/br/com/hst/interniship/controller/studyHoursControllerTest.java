package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.*;
import br.com.hst.interniship.model.dto.*;
import br.com.hst.interniship.repository.*;
import br.com.hst.interniship.service.AuthService;
import br.com.hst.interniship.model.BaseResponse;
import br.com.hst.interniship.service.Study_HoursService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class studyHoursControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccessRepository accessRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private Study_HoursRepository study_hoursRepository;

    @Autowired
    private Study_HoursService service;

    @Autowired
    private AuthService authService;

    private StudyHoursAddDTO dto;
    private PersonModel person;
    private MaterialModel material;
    private AccessModel access;

    @BeforeEach
    void setup() {
        study_hoursRepository.deleteAll();
        accessRepository.deleteAll();
        personRepository.deleteAll();
        materialRepository.deleteAll();

        person = createPerson();
        material = createMaterial(person);

        study_hoursModelDelete(person, material);

        access = new AccessModel();
        access.setRequestID("REQ-001");
        access.setLogin("teste");
        access.setPassword("123");
        accessRepository.save(access);

        dto = new StudyHoursAddDTO(
                "REQ-001",
                new StudyHoursPersonDTO("0987654321"),
                new StudyHoursMaterialDTO("LUA"),
                5.0
        );

        Authentication authentication = new Authentication() {
            public Collection<? extends GrantedAuthority> getAuthorities() { return Collections.emptyList(); }
            public Object getCredentials() { return access.getPassword(); }
            public Object getDetails() { return null; }
            public Object getPrincipal() { return access; }
            public boolean isAuthenticated() { return true; }
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException { }
            public String getName() { return access.getLogin(); }
        };

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    PersonModel createPerson() {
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

    Study_HoursModel study_hoursModelDelete(PersonModel personModel, MaterialModel materialModel){
        Study_HoursModel study_hoursModel = new Study_HoursModel();
        study_hoursModel.setHours(10.0);
        study_hoursModel.setPerson(personModel);
        study_hoursModel.setMaterial(materialModel);
        return study_hoursRepository.save(study_hoursModel);
    }

    @Nested
    @DisplayName("Endpoint: /study/launch")
    class LaunchEndpoint {

        @Test
        @DisplayName("Deve lançar horas com sucesso e retornar corpo esperado")
        void deveLancarHorasComSucesso() throws Exception {
            mockMvc.perform(post("/study/launch")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.operationCode").value(OperationCode.SUCCESSFUL_Operation.getCode()))
                    .andExpect(jsonPath("$.returnDescription").exists());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é null")
        void deveRetornarErro_DocumentNull() {
            StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(null), new StudyHoursMaterialDTO("MAT"), 5.0);
            BaseResponse response = service.addHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é vazio")
        void deveRetornarErro_DocumentVazio() {
            StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(""), new StudyHoursMaterialDTO("MAT"), 5.0);
            BaseResponse response = service.addHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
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
        @DisplayName("Deve retornar erro quando materialCode é vazio")
        void deveRetornarErro_MaterialCodeVazio() {
            StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(""), 5.0);
            BaseResponse response = service.addHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando materialCode é null")
        void deveRetornarErro_MaterialCodeNull() {
            StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(null), 5.0);
            BaseResponse response = service.addHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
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
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID é vazio")
        void deveRetornarErro_RequestIdVazio() {
            StudyHoursAddDTO dto = new StudyHoursAddDTO("", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()), 5.0);
            BaseResponse response = service.addHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando material não existe")
        void deveRetornarErro_MaterialNaoExiste() {
            StudyHoursAddDTO dto = new StudyHoursAddDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO("IVL"), 5.0);
            BaseResponse response = service.addHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
        }

    }

    @Nested
    @DisplayName("Endpoint: /study/delete")
    class DeleteEndpoint {

        @Test
        @DisplayName("Deve deletar horas com sucesso e retornar corpo esperado")
        void deveDeletarHorasComSucesso() throws Exception {
            StudyHoursDeleteDTO deleteDto = new StudyHoursDeleteDTO(
                    new StudyHoursPersonDTO("0987654321"),
                    new StudyHoursMaterialCodeDeleteDTO("LUA"),
                    "REQ-001",
                    10.0
            );


            mockMvc.perform(delete("/study/delete")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(deleteDto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.operationCode").value(OperationCode.SUCCESSFUL_Operation.getCode()))
                    .andExpect(jsonPath("$.returnDescription").exists());
        }

        @Test
        @DisplayName("Deve subtrair horas corretamente quando horas a remover são menores que registradas")
        void deveSubtrairHorasComH2() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(
                    new StudyHoursPersonDTO(person.getDocument()),
                    new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()),
                    "REQ-001",
                    5.0
            );

            BaseResponse response = service.delete(dto);

            Study_HoursModel updated = study_hoursRepository.findFirstByPersonAndMaterial(person, material).get();

            assertThat(updated.getHours()).isEqualTo(5.0);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve deletar horas completamente quando horas a remover igualam as registradas")
        void deveDeletarHorasCompletamenteComH2() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(
                    new StudyHoursPersonDTO(person.getDocument()),
                    new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()),
                    "REQ-001",
                    10.0
            );

            BaseResponse response = service.delete(dto);

            Optional<Study_HoursModel> deleted = study_hoursRepository.findFirstByPersonAndMaterial(person, material);

            assertThat(deleted).isEmpty();
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando horas a deletar são maiores que as registradas")
        @Transactional
        void deveRetornarErroQuandoHorasMaiorQueRegistradas() {
            personRepository.save(person);
            materialRepository.save(material);

            Study_HoursModel existingHours = new Study_HoursModel();
            existingHours.setPerson(person);
            existingHours.setMaterial(material);
            existingHours.setHours(10.0);
            study_hoursRepository.save(existingHours);

            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(
                    new StudyHoursPersonDTO(person.getDocument()),
                    new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()),
                    "REQ-002",
                    15.0
            );

            BaseResponse response = service.delete(dto);

            assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());

            Study_HoursModel stillExists = study_hoursRepository.findFirstByPersonAndMaterial(person, material).orElse(null);
            assertThat(stillExists).isNotNull();
            assertThat(stillExists.getHours()).isEqualTo(10.0);
        }

        @Test
        @DisplayName("Deve deletar todas as horas quando materialCode é null")
        void deveDeletarTodasHorasSemMaterialComH2() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(
                    new StudyHoursPersonDTO(person.getDocument()),
                    null,
                    "REQ-001",
                    null
            );

            BaseResponse response = service.delete(dto);

            List<Study_HoursModel> allHours = study_hoursRepository.findByPerson(person);

            assertThat(allHours).isEmpty();
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é null")
        void deveRetornarErro_DocumentNull() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(null), new StudyHoursMaterialCodeDeleteDTO("MAT"), "REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é vazio")
        void deveRetornarErro_DocumentVazio() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(""), new StudyHoursMaterialCodeDeleteDTO("MAT"), "REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento tem tamanho inválido")
        void deveRetornarErro_DocumentTamanhoInvalido() {
            String doc = "A".repeat(33);
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(doc), new StudyHoursMaterialCodeDeleteDTO("MAT"), "REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento está errado")
        void deveRetornarErro_DocumentEstaErrado() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO("1inubf2u1034"), new StudyHoursMaterialCodeDeleteDTO("MAT"), "REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando materialCode tem tamanho inválido")
        void deveRetornarErro_MaterialCodeTamanhoInvalido() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO("LONGCODE"), "REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando materialCode é vazio")
        void deveRetornarErro_MaterialCodeVazio() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()),new StudyHoursMaterialCodeDeleteDTO(""),"REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID tem tamanho inválido")
        void deveRetornarErro_RequestIdTamanhoInvalido() {
            String req = "R".repeat(33);
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), req, 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando horas é null")
        void deveRetornarErro_HorasNull() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), "REQ-001", null);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando horas é maior que 9999")
        void deveRetornarErro_HorasMaiorQueLimite() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), "REQ-001", 10000.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_MAX_RANGE.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando horas é menor que 1")
        void deveRetornarErro_HorasMenorQueUm() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), "REQ-001", 0.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando horas é negativa")
        void deveRetornarErro_HorasNegativa() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), "REQ-001", -5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID é nulo")
        void deveRetornarErro_RequestIdNulo() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), null, 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID é vazio")
        void deveRetornarErro_RequestIdVazio() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), "", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando material não existe")
        void deveRetornarErro_MaterialNaoExiste() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialCodeDeleteDTO("IVL"), "REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando pessoa não existe")
        void deveRetornarErro_PessoaNaoExiste() {
            StudyHoursDeleteDTO dto = new StudyHoursDeleteDTO(new StudyHoursPersonDTO("0000000000"), new StudyHoursMaterialCodeDeleteDTO(material.getMaterialCode()), "REQ-001", 5.0);
            BaseResponse response = service.delete(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
        }

    }

    @Nested
    @DisplayName("Endpoint: /study/get")
    class GetEndpoint {

        @Test
        @DisplayName("Deve buscar horas com sucesso e retornar corpo esperado")
        void deveBuscarHorasComSucesso() throws Exception {
            StudyHoursGetDTO dto = new StudyHoursGetDTO(
                    "REQ-001",
                    new StudyHoursPersonDTO("0987654321"),
                    new StudyHoursMaterialDTO("LUA")
            );

            mockMvc.perform(get("/study/get")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.operationCode").value(OperationCode.SUCCESSFUL_Operation.getCode()))
                    .andExpect(jsonPath("$.returnDescription").exists());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é null")
        void deveRetornarErro_DocumentNull() {
            StudyHoursGetDTO dto = new StudyHoursGetDTO("REQ-001", new StudyHoursPersonDTO(null), new StudyHoursMaterialDTO("MAT"));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é vazio")
        void deveRetornarErro_DocumentVazio() {
            StudyHoursGetDTO dto = new StudyHoursGetDTO("REQ-001", new StudyHoursPersonDTO(""), new StudyHoursMaterialDTO("MAT"));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento tem tamanho inválido")
        void deveRetornarErro_DocumentTamanhoInvalido() {
            String doc = "A".repeat(33);
            StudyHoursGetDTO dto = new StudyHoursGetDTO("REQ-001", new StudyHoursPersonDTO(doc), new StudyHoursMaterialDTO("MAT"));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando pessoa não existe")
        void deveRetornarErro_PessoaNaoExiste() {
            StudyHoursGetDTO dto = new StudyHoursGetDTO("REQ-001", new StudyHoursPersonDTO("0000000000"), new StudyHoursMaterialDTO(material.getMaterialCode()));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
        }

        @Test
        @DisplayName("Deve retornar todas as horas do document quando materialCode é vazio")
        void deveRetornarTodasHoras_MaterialCodeVazio() {
            StudyHoursGetDTO dto = new StudyHoursGetDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()),new StudyHoursMaterialDTO(""));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID tem tamanho inválido")
        void deveRetornarErro_RequestIdTamanhoInvalido() {
            String req = "R".repeat(33);
            StudyHoursGetDTO dto = new StudyHoursGetDTO(req, new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.VARIABLE_MAX_CHARACTER.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID é nulo")
        void deveRetornarErro_RequestIdNulo() {
            StudyHoursGetDTO dto = new StudyHoursGetDTO(
                    null,
                    new StudyHoursPersonDTO(person.getDocument()),
                    new StudyHoursMaterialDTO(material.getMaterialCode())
            );

            BaseResponse response = service.findStudyHours(dto);

            // Verifica se o OperationCode retornado é o esperado
            assertThat(response.getOperationCode())
                    .isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }


        @Test
        @DisplayName("Deve retornar erro quando requestID é vazio")
        void deveRetornarErro_RequestIdVazio() {
            StudyHoursGetDTO dto = new StudyHoursGetDTO("", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando material não existe")
        void deveRetornarErro_MaterialNaoExiste() {
            StudyHoursGetDTO dto = new StudyHoursGetDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO("INV"));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_NotFound.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando não há horas lançadas")
        void deveRetornarErro_SemHorasLançadas() {
            study_hoursRepository.deleteAll();
            StudyHoursGetDTO dto = new StudyHoursGetDTO("REQ-001", new StudyHoursPersonDTO(person.getDocument()), new StudyHoursMaterialDTO(material.getMaterialCode()));
            BaseResponse response = service.findStudyHours(dto);
            assertThat(response.getOperationCode()).isEqualTo(OperationCode.HOURS_NotFound.getCode());
        }
    }

}

