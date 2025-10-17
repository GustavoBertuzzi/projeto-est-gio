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
public class GetMaterialTest {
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

    //getMaterial_DocumentAndMaterialCode_returnSuccess()
    @Test
    @DisplayName("Deve retornar sucesso ao buscar material por documento e código de material existentes")
    void getMaterial_DocumentAndMaterialCode_returnSuccess() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.SUCCESSFUL_Operation.getCode()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.responseObject[0].materialCode").value("LUA"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.responseObject[0].materialName").value("Curso Avançado em Linguagem LUA"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.responseObject[0].source").value("www.lualearn.com.br/home"));
    }

    //getMaterial_DocumentExistAndMaterialCodeIsNull_returnSuccess()
    @Test
    @DisplayName("Deve retornar sucesso ao buscar material apenas pelo documento, quando o código for nulo")
    void getMaterial_DocumentExistAndMaterialCodeIsNull_returnSuccess() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO(null));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.SUCCESSFUL_Operation.getCode()));
    }

    //getMaterial_DocumentExistAndMaterialCodeIsEmpty_returnSuccess()
    @Test
    @DisplayName("Deve retornar sucesso ao buscar material apenas pelo documento, quando o código estiver vazio")
    void getMaterial_DocumentExistAndMaterialCodeIsEmpty_returnSuccess() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO(" "));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.SUCCESSFUL_Operation.getCode()));
    }

    //getMaterial_RequestIdIsNull()
    @Test
    @DisplayName("Deve retornar Failure quando o requestID for nulo")
    void getMaterial_RequestIdIsNull_returnFailure() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                null, new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    //getMaterial_RequestIdIsEmpty()
    @Test
    @DisplayName("Deve retornar Failure quando o requestID estiver vazio")
    void getMaterial_RequestIdIsEmpty_returnFailure() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                " ", new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    //getMaterial_RequestIdIsInvalid()
    @Test
    void getMaterial_RequestIdIsInvalid_returnFailure() throws Exception {
        String requestInvalid = "A".repeat(33);
        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                requestInvalid, new DocumentDTO("123456789"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));
    }

    //getMaterial_DocumentIsNull()
    @Test
    @DisplayName("Deve retornar Failure quando o documento for nulo")
    void getMaterial_DocumentIsNull_returnFailure() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ-001", new DocumentDTO(null), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    //getMaterial_DocumentIsEmpty()
    @Test
    @DisplayName("Deve retornar Failure quando o documento estiver vazio")
    void getMaterial_DocumentIsEmpty_returnFailure() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ-001", new DocumentDTO(" "), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    //getMaterial_DocumentIsInvalid()
    @Test
    void getMaterial_DocumentIdIsInvalid_returnFailure() throws Exception {
        String documentInvalid = "A".repeat(33);
        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ-001", new DocumentDTO(documentInvalid), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));
    }

    //getMaterial_DocumentNotFound()
    @Test
    @DisplayName("Deve retornar Failure quando o documento não for encontrado")
    void getMaterial_DocumentNotFound_returnFailure() throws Exception {

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ-001", new DocumentDTO("987654321"), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.MATERIAL_NotFound.getCode()));
    }

    //getMaterial_DocumentExistButMaterialCodeNotFound()
    @Test
    @DisplayName("Deve retornar Failure quando o documento existir mas o código do material não for encontrado")
    void getMaterial_DocumentExistButMaterialCodeNotFound_returnSuccess() throws Exception {
        String inexistingDocument = "111111111";

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ001", new DocumentDTO(inexistingDocument), new MaterialCodeDTO("LUA"));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.MATERIAL_NotFound.getCode()));
    }

    //getMaterial_DocumentExistButMaterialCodeIsInvalid()
    @Test
    @DisplayName("Deve retornar Failure quando o documento existir mas for inválido")
    void getMaterial_DocumentExistButMaterialCodeIsInvalid_returnSuccess() throws Exception {
        String codeInvalid = "A".repeat(34);

        MaterialGetRequestDTO dto = new MaterialGetRequestDTO(
                "REQ001", new DocumentDTO("123456789"), new MaterialCodeDTO(codeInvalid));

        mockMvc.perform(get("/material/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.MATERIAL_NotFound.getCode()));
    }
}
