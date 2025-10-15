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
public class DeleteMaterialTest {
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
    @DisplayName("Deve retornar sucesso ao deletar material por documento e código de material")
    void deleteMaterial_withMaterialCode_returnSuccess() throws Exception {

        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.SUCCESSFUL_Operation.getCode()));

        Optional<MaterialModel> deletedMaterial = materialRepository.findByIdPersonAndMaterialCode(person.getIdPerson(), "LUA");

        assertThat(deletedMaterial.isEmpty()).isTrue();
    }

    //deleteMaterial_MaterialCodeIsNull_returnSuccess()
    @Test
    @DisplayName("Deve retornar sucesso ao deletar todos os materiais da pessoa quando materialCode for nulo")
    void deleteMaterial_MaterialCodeIsNull_returnSuccess() throws Exception {

        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO(null));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.SUCCESSFUL_Operation.getCode()));

        List<MaterialModel> deletedMaterial = materialRepository.findByIdPerson(person.getIdPerson());
        assertThat(deletedMaterial.isEmpty()).isTrue();
    }

    //deleteMaterial_MaterialCodeIsEmpty_returnSuccess()
    @Test
    @DisplayName("Deve retornar sucesso ao deletar todos os materiais da pessoa quando materialCode estiver vazio")
    void deleteMaterial_MaterialCodeIsEmpty_returnSuccess() throws Exception {

        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO(" "));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.SUCCESSFUL_Operation.getCode()));

        List<MaterialModel> deletedMaterial = materialRepository.findByIdPerson(person.getIdPerson());
        assertThat(deletedMaterial.isEmpty()).isTrue();
    }

    //deleteMaterial_RequestIdIsNull_returnFailure()
    @Test
    @DisplayName("Deve retornar Failure quando o requestId for nulo")
    void deleteMaterial_RequestIdIsNull_returnFailure() throws Exception {
        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                null, new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        Optional<MaterialModel> deletedMaterial = materialRepository.findByIdPersonAndMaterialCode(person.getIdPerson(), "LUA");

        assertThat(deletedMaterial.isPresent()).isTrue();
    }

    //deleteMaterial_RequestIdIsEmpty_returnFailure()
    @Test
    @DisplayName("Deve retornar Failure quando o requestId estiver vazio")
    void deleteMaterial_RequestIdIsEmpty_returnFailure() throws Exception {
        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                " ", new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        Optional<MaterialModel> deletedMaterial = materialRepository.findByIdPersonAndMaterialCode(person.getIdPerson(), "LUA");

        assertThat(deletedMaterial.isPresent()).isTrue();
    }

    //deleteMaterial_RequestIdIsInvalid_returnFailure()
    /*@Test
    void deleteMaterial_RequestIdIsInvalid_returnFailure() throws Exception {
        String request33 = "A".repeat(33);

        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                request33, new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        Optional<MaterialModel> deletedMaterial = materialRepository.findByIdPersonAndMaterialCode(person.getIdPerson(), "LUA");

        assertThat(deletedMaterial.isPresent()).isTrue();
    }*/

    //deleteMaterial_DocumentIsNull_returnFailure()
    @Test
    @DisplayName("Deve retornar Failure quando o documento for nulo")
    void deleteMaterial_DocumentIsNull_returnFailure() throws Exception {
        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO(null), new MaterialCodeDTO(" "));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        List<MaterialModel> deletedMaterial = materialRepository.findByIdPerson(person.getIdPerson());
        assertThat(deletedMaterial.isEmpty()).isFalse();
    }

    //deleteMaterial_DocumentIsEmpty_returnFailure()
    @Test
    @DisplayName("Deve retornar Failure quando o documento estiver vazio")
    void deleteMaterial_DocumentIsEmpty_returnFailure() throws Exception {
        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO(" "), new MaterialCodeDTO(" "));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        List<MaterialModel> deletedMaterial = materialRepository.findByIdPerson(person.getIdPerson());
        assertThat(deletedMaterial.isEmpty()).isFalse();
    }

    //deleteMaterial_DocumentIsInvalid_returnFailure()
    @Test
    @DisplayName("Deve retornar Failure quando o documento for inválido")
    void deleteMaterial_DocumentIsInvalid_returnFailure() throws Exception {
        String document33 = "A".repeat(33);

        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO(document33), new MaterialCodeDTO("MAT"));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));

        List<MaterialModel> deletedMaterial = materialRepository.findByIdPerson(person.getIdPerson());
        assertThat(deletedMaterial.isEmpty()).isFalse();
    }

    //deleteMaterial_DocumentExistsButMaterialNot_returnFailure()
    @Test
    @DisplayName("Deve retornar Failure quando o documento existir mas o código do material não for encontrado")
    void deleteMaterial_DocumentExistsButMaterialCodeNot_returnFailure() throws Exception {
        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO("?D)"));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.MATERIAL_NotFound.getCode()));

        List<MaterialModel> deletedMaterial = materialRepository.findByIdPerson(person.getIdPerson());
        assertThat(deletedMaterial.isEmpty()).isFalse();
    }

    //deleteMaterial_MaterialCodeIsInvalid_returnFailure()
    /*@Test
    void deleteMaterial_DocumentExistsMaterialCodeIsInvalid_returnFailure() throws Exception {
        String document33 = "A".repeat(33);

        MaterialDeleteDTO dto = new MaterialDeleteDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO(document33));

        mockMvc.perform(delete("/material/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

        List<MaterialModel> deletedMaterial = materialRepository.findByIdPerson(person.getIdPerson());
        assertThat(deletedMaterial.isEmpty()).isFalse();
    }*/
}
