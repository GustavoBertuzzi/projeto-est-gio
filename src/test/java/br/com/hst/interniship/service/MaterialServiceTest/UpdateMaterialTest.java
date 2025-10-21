package br.com.hst.interniship.service.MaterialServiceTest;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.materialDTO.*;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import br.com.hst.interniship.service.AccessTokenService;
import br.com.hst.interniship.service.BaseResponse;
import br.com.hst.interniship.service.MaterialService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class UpdateMaterialTest {
    @Autowired
    PersonRepository personRepository;
    @Autowired
    MaterialRepository materialRepository;
    @Autowired
    EntityManager entityManager;
    @Autowired
    Study_HoursRepository studyHoursRepository;
    @Autowired
    AuditoryProducer auditoryProducer;
    @Autowired
    MaterialService materialService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    AccessTokenService tokenService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private ObjectMapper objectMapper;

    private static Validator validator;
    private PersonModel person;
    private MaterialModel material;
    private PersonModel personModelg;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @BeforeEach
    void setup() {
        AccessModel fakeUser = new AccessModel();
        fakeUser.setLogin("Gustavo");
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(fakeUser, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        person = createPerson();
        material = createMaterial(person);
    }


    PersonModel createPerson() {
        PersonModel person = new PersonModel();
        person.setName("Gustavo");
        person.setDocument("123456789");
        person.setAge(10);
        //person.setPassword("123456");
        person.setOcupation("junior");
        return personRepository.save(person);
    }

    PersonModel createPersonWithId() {
        PersonModel person = new PersonModel();
        person.setIdPerson(1L);
        person.setName("Gustavo");
        person.setDocument("1234567890");
        person.setAge(10);
        //person.setPassword("123456");
        person.setOcupation("junior");
        return personRepository.save(person);
    }


    PersonModel createPerson2() {
        PersonModel person = new PersonModel();
        person.setName("Pedro");
        person.setDocument("0987654321");
        person.setAge(24);
        //person.setPassword("123456");
        person.setOcupation("Sênior");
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
    @DisplayName("Deve atualizar o material com sucesso quando todos os dados forem válidos")
    void updateMaterial_SuccessfulUpdate_returnsSuccess() throws Exception {
        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", "LUA", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.SUCCESSFUL_Operation.getCode()));


        MaterialModel updated = materialRepository
                .findByIdPersonAndMaterialCode(person.getIdPerson(), "LUA").orElseThrow();


        System.out.println("Data da última atualização do material : " + updated.getDtEnd());
        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());
    }

    @Test
    @DisplayName("Deve retornar Failure quando o documento da pessoa não for encontrado")
    void updateMaterial_PersonNotFound_returnFailure() throws Exception {
        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("10203040"),
                new MaterialInnerDTO("Material Secundário", "LUA", "www.youtube.com")
        );

        personRepository.findByDocument("10203040");

        mockMvc.perform(put("/material/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.PERSON_NotFound.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando o material não for encontrado para atualização")
    void updateMaterial_MaterialNotFound_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", "MAT", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.MATERIAL_NotFound.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());
    }

    @Test
    void updateMaterial_MaterialCodeIsOversized_returnsFailure() throws Exception {
        String oversizeMaterialCode = "A".repeat(33);

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", oversizeMaterialCode, "www.youtube.com")
        );

        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando o código do material for nulo")
    void updateMaterial_MaterialCodeIsNull_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", null, "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando o código do material estiver vazio")
    void updateMaterial_MaterialCodeIsEmpty_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", " ", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando o nome do material for nulo")
    void updateMaterial_MaterialNameIsNull_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO(null, "LUA", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando o nome do material estiver vazio")
    void updateMaterial_MaterialNameIsEmpty_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO(" ", "LUA", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    void updateMaterial_MaterialNameIsOversized_returnsFailure() throws Exception {
        String oversizeMaterialName = "A".repeat(33);

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO(oversizeMaterialName, "LUA", "www.youtube.com")
        );

        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando a fonte (source) estiver vazia")
    void updateMaterial_SourceIsEmpty_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", "LUA", " ")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando a fonte (source) for nula")
    void updateMaterial_SourceIsNull_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                "REQ-002",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", "LUA", null)
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }



    @Test
    @DisplayName("Deve retornar Failure quando o requestID for nulo")
    void updateMaterial_RequestIdIsNull_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                null,
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", "LUA", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    @DisplayName("Deve retornar Failure quando o requestID estiver vazio")
    void updateMaterial_RequestIdIsEmpty_returnFailure() throws Exception {

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                " ",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", "LUA", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());

    }

    @Test
    void updateMaterial_RequestIdIsOversized_returnsFailure() throws Exception {
        String oversizeRequest = "A".repeat(33);

        MaterialRequestDTO dtoUpdate = new MaterialRequestDTO(
                oversizeRequest,
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Material Secundário", "LUA", "www.youtube.com")
        );


        mockMvc.perform(put("/material/update")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));

        assertEquals(material.getMaterialName(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getMaterialName());
        assertEquals(material.getSource(), materialRepository.findById(material.getIdMaterial()).orElseThrow().getSource());
    }

}
