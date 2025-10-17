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
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
public class InsertMaterialTest {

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

    private void testAuthenticatedUser() {
        AccessModel fakeUser = new AccessModel();
        fakeUser.setLogin("Gustavo");
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(fakeUser, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private void insertPersonAndMaterial() {
        PersonModel person = createPerson();
        MaterialModel material = createMaterial(person);
    }


    @Test
    @DisplayName("Deve retornar Failure quando o documento da pessoa não for encontrado")
    void insertMaterial_PersonNotFound_returnsFailure() {

        MaterialRequestDTO materialRequestDTO = new MaterialRequestDTO("REQ-001", new DocumentDTO("87547378"),
                new MaterialInnerDTO(
                "Curso de Java",
                "JV1",
                "www.exemplo.com"
        ));

        personRepository.findByDocument(materialRequestDTO.person().document());

        BaseResponse response = materialService.insertMaterial(materialRequestDTO);

        assertEquals(OperationCode.PERSON_NotFound.getCode(), response.getOperationCode());
        assertEquals(OperationCode.PERSON_NotFound.getDescription(), response.getReturnDescription());
        assertEquals(OperationCode.PERSON_NotFound.getHttpStatus(), response.getHttpStatus());

        assertTrue(materialRepository.findByPersonDocument("87547378").isEmpty());
    }

    @Test
    @DisplayName("Deve retornar Failure quando o material já estiver vinculado à pessoa")
    void insertMaterial_MaterialStillRelated_returnsFailure() {
        personRepository.findByDocument("123456789");
        personRepository.existsByDocument("123456789");

        MaterialRequestDTO materialRequestDTO = new MaterialRequestDTO("REQ-001", new DocumentDTO("123456789"),
                new MaterialInnerDTO("Curso em Lua", "LUA", "youtube.com"));

        BaseResponse response = materialService.insertMaterial(materialRequestDTO);

        MaterialRequestDTO materialRequestDTO2 = new MaterialRequestDTO("REQ-002", new DocumentDTO("123456789"),
                new MaterialInnerDTO("Curso de Programação", "LUA", "Udemy.com.br"));

        BaseResponse response2 = materialService.insertMaterial(materialRequestDTO2);

        assertEquals(OperationCode.MATERIAL_StillRelated.getCode(), response2.getOperationCode());
        assertEquals(OperationCode.MATERIAL_StillRelated.getDescription(), response2.getReturnDescription());
        assertEquals(OperationCode.MATERIAL_StillRelated.getHttpStatus(), response2.getHttpStatus());

        List<MaterialModel> materiais = materialRepository.findAll();
        assertEquals(1, materiais.size(), "This material is already linked to this person");
    }
    @Test
    @DisplayName("Deve retornar Success quando a pessoa for encontrada e o material inserido com sucesso")
    void insertMaterial_PersonFound_returnsSuccess() {
        PersonModel person2 = createPerson2();
        MaterialRequestDTO materialRequestDTO = new MaterialRequestDTO(
                "REQ-001", new DocumentDTO(person2.getDocument()), new MaterialInnerDTO(
                        "Curso em LUA", "LUA", "www.udemy.com"
        ));

        BaseResponse response = materialService.insertMaterial(materialRequestDTO);

        assertEquals(OperationCode.SUCCESSFUL_Operation.getCode(), response.getOperationCode());
        assertEquals(OperationCode.SUCCESSFUL_Operation.getDescription(), response.getReturnDescription());
        assertEquals(OperationCode.SUCCESSFUL_Operation.getHttpStatus(), response.getHttpStatus());

        List<MaterialModel> materiais = materialRepository.findByIdPerson(person2.getIdPerson());
        assertEquals(1, materiais.size(), "Operation Successful");

        MaterialModel materialZero = materiais.get(0);

        assertEquals("LUA", materialZero.getMaterialCode());
        assertEquals("Curso em LUA", materialZero.getMaterialName());
        assertEquals("www.udemy.com", materialZero.getSource());

        assertNotNull(materialZero.getIdPerson(), "Material deve estar associado a uma pessoa");
    }



    @Test
    @DisplayName("Deve retornar Failure quando o nome do material for nulo")
    void insertMaterial_MaterialNameIsNull_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO(null, "MAT", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }


    @Test
    @DisplayName("Deve retornar Failure quando o nome do material estiver vazio")
    void insertMaterial_MaterialNameIsEmpty_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO(" ", "MAT", "www.udemy.com")
        );
        mockMvc.perform(post("/material/insert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));

    }

    @Test
    @DisplayName("Deve retornar Failure quando o código do material for nulo")
    void insertMaterial_MaterialCodeIsNull_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", null, "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando o código do material estiver vazio")
    void insertMaterial_MaterialCodeIsEmpty_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", " ", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando o código do material for inválido (ultrapassar o limite permitido)")
    void insertMaterial_InvalidMaterialCode_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", "MATERIALcode", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando o requestId for nulo")
    void insertMaterial_RequestIdIsNull_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                null,
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", "MAT", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando o requestId estiver vazio")
    void insertMaterial_RequestIdIsEmpty_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                " ",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", "MAT", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando a fonte (source) estiver vazia")
    void insertMaterial_SourceIsEmpty_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", "MAT", " ")
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando a fonte (source) for nula")
    void insertMaterial_SourceIsNull_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", "MAT", null)
        );

        mockMvc.perform(post("/material/insert")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando o documento for nulo")
    void insertMaterial_DocumentIsNull_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO(null),
                new MaterialInnerDTO("Matéria-001", "MAT", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert").contentType(MediaType.APPLICATION_JSON).content(
                objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    @Test
    @DisplayName("Deve retornar Failure quando o documento estiver vazio")
    void insertMaterial_DocumentIsEmpty_returnsFailure() throws Exception {
        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO(" "),
                new MaterialInnerDTO("Matéria-001", "MAT", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert").contentType(MediaType.APPLICATION_JSON).content(
                        objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.ARGUMENT_NullOrEmpty.getCode()));
    }

    // Os testes comentados a baixo tratam das exceções de atributos cujo passam de 32 caracteres
    // Preciso atualizar adicionando erros e um OperationCode para atributos que ultrapassem este limite

    @Test
    void insertMaterial_DocumentIsOversized_returnsFailure() throws Exception {
        AccessModel fakeUser = new AccessModel();
        fakeUser.setLogin("Gustavo");
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(fakeUser, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String materialCode = "A".repeat(33);

        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", materialCode, "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert").contentType(MediaType.APPLICATION_JSON).content(
                        objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));
    }

    @Test
    void insertMaterial_MaterialNameIsOversized_returnsFailure() throws Exception {
        AccessModel fakeUser = new AccessModel();
        fakeUser.setLogin("Gustavo");
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(fakeUser, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String materialName = "A".repeat(33);

        MaterialRequestDTO dto = new MaterialRequestDTO(
                "REQ-001",
                new DocumentDTO("123456789"),
                new MaterialInnerDTO(materialName, "MAT", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert").contentType(MediaType.APPLICATION_JSON).content(
                        objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));
    }

    @Test
    void insertMaterial_RequestIdIsOversized_returnsFailure() throws Exception {
        AccessModel fakeUser = new AccessModel();
        fakeUser.setLogin("Gustavo");
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(fakeUser, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String request = "A".repeat(33);

        MaterialRequestDTO dto = new MaterialRequestDTO(
                request,
                new DocumentDTO("123456789"),
                new MaterialInnerDTO("Matéria-001", "MAT", "www.udemy.com")
        );

        mockMvc.perform(post("/material/insert").contentType(MediaType.APPLICATION_JSON).content(
                        objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.operationCode")
                        .value(OperationCode.VARIABLE_MAX_CHARACTER.getCode()));
    }






}
