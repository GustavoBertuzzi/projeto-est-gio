package br.com.hst.interniship.repository;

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
public class MaterialRepositoryTest {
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

    // ------------------- Procura uma pessoa por um ID Person -------------------

    @Test
    @DisplayName("Deve retornar com sucesso o usuário pelo seu Id")
    void findByIdPerson_existingId_returnsSuccess() {
        Optional<PersonModel> personModel = personRepository.findById(person.getIdPerson());
        assertThat(personModel.isPresent()).isTrue();
        assertThat(personModel.get().getName()).isEqualTo("Gustavo");
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar usuário com Id inexistente")
    void findByIdPerson_nonExistingId_returnsFailure() {
        Long idRandom = 9999L;
        Optional<PersonModel> person = personRepository.findById(idRandom);
        assertThat(person).isEmpty();
    }

    // ------------------- Encontrar Material por MaterialCode -------------------

    @Test
    @DisplayName("Deve retornar sucesso ao buscar material pelo código existente")
    void findByMaterialCode_existingCode_returnsSuccess() {
        Optional<MaterialModel> response = this.materialRepository.findByMaterialCode(material.getMaterialCode());

        assertThat(response.isPresent()).isTrue();
        assertThat(response.get().getMaterialName()).isEqualTo("Curso Avançado em Linguagem LUA");
    }

    @Test
    @DisplayName("Deve retornar vazio ao buscar material com código inexistente")
    void findByMaterialCode_nonExistingCode_returnsFailure() {
        String materialCode = "?))";
        Optional<MaterialModel> response = this.materialRepository.findByMaterialCode(materialCode);

        assertThat(response).isEmpty();
    }

    // ------------------- Verificar se Existe Material por MaterialCode e ID Person-------------------

    @Test
    @DisplayName("Deve retornar verdadeiro quando existir um material com código e ID da pessoa correspondentes")
    void existsByMaterialCodeAndIdPerson_existingCodeAndPerson_returnsSuccess() {

        boolean exists = materialRepository.existsByMaterialCodeAndIdPerson(material.getMaterialCode(), person.getIdPerson());
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Deve retornar falso quando o ID da pessoa não existir, mesmo com código de material válido")
    void existsByMaterialCodeAndIdPerson_nonExistingPerson_returnsFailure() {
        Long idRandom = 9999L;
        boolean exists = materialRepository.existsByMaterialCodeAndIdPerson(material.getMaterialCode(), idRandom);
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Deve retornar falso quando o código do material não existir, mesmo com ID da pessoa válido")
    void existsByMaterialCodeAndIdPerson_nonExistingMaterialCode_returnsFailure() {
        boolean exists = materialRepository.existsByMaterialCodeAndIdPerson("?!@", person.getIdPerson());
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Deve retornar falso quando o código do material e o ID da pessoa não existirem")
    void existsByMaterialCodeAndIdPerson_nonExistingCodeAndPerson_returnsFailure() {
        Long idRandom = 9999L;
        boolean exists = materialRepository.existsByMaterialCodeAndIdPerson("?!@", idRandom);
        assertThat(exists).isFalse();
    }

    // ---------------- Verifica se Existe Material por ID Person, MaterialCode, menos um Id Material ----------------


    @Test
    @DisplayName("Deve retornar falso quando o ID do material é o mesmo que o fornecido")
    void existsByMaterialCodeAndIdPersonAndIdMaterialNot_sameId_returnsFailure() {
        boolean exists = materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(material.getMaterialCode(), material.getIdPerson(), material.getIdMaterial());
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Deve retornar verdadeiro quando existir material duplicado com mesmo código e pessoa, mas ID diferente")
    void existsByMaterialCodeAndIdPersonAndIdMaterialNot_duplicateMaterial_returnsSuccess() {
        PersonModel person2 = createPerson2();
        MaterialModel material2 = createMaterial(person2);
        material2.setMaterialCode(material.getMaterialCode());
        material2.setIdPerson(person2.getIdPerson());
        materialRepository.save(material2);

        boolean exists = materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(material2.getMaterialCode(), person2.getIdPerson(), material.getIdMaterial());

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Deve retornar falso quando o ID da pessoa não existir")
    void existsByMaterialCodeAndIdPersonAndIdMaterialNot_nonExistingPerson_returnsFailure() {
        Long idRandom = 9999L;
        boolean exists = materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(material.getMaterialCode(), idRandom, material.getIdMaterial());
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Deve retornar falso quando o código do material não existir")
    void existsByMaterialCodeAndIdPersonAndIdMaterialNot_nonExistingMaterialCode_returnsFailure() {
        String materialCode = "$?S";
        boolean exists = materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(materialCode, material.getIdPerson(), material.getIdMaterial());
        assertThat(exists).isFalse();

    }

    @Test
    @DisplayName("Deve retornar verdadeiro quando o ID do material fornecido for null")
    void existsByMaterialCodeAndIdPersonAndIdMaterialNot_idMaterialNull_returnsSuccess() {
        boolean exists = materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(material.getMaterialCode(), material.getIdPerson(), null);
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Deve retornar sucesso quando o ID do material fornecido não existir")
    void existsByMaterialCodeAndIdPersonAndIdMaterialNot_nonExistingIdMaterial_returnsFailure() {
        Long idMaterialRandom = 9999L;
        boolean exists = materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(material.getMaterialCode(), material.getIdPerson(), idMaterialRandom);
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Deve retornar falso quando o código do material e o ID da pessoa não existirem")
    void existsByMaterialCodeAndIdPersonAndIdMaterialNot_nonExistingCodeAndPerson_returnsFailure() {
        boolean exists = materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot("2%u", 999L, material.getIdMaterial());
        assertThat(exists).isFalse();
    }


    // ------------------- Encontrar Material por ID Person e MaterialCode -------------------


    @Test
    @DisplayName("Deve retornar sucesso ao buscar material existente pelo ID da pessoa e código do material")
    void findByIdPersonAndMaterialCode_existingPersonAndCode_returnsSuccess() {

        Optional<MaterialModel> materialOpt = this.materialRepository.findByIdPersonAndMaterialCode(material.getIdPerson(), material.getMaterialCode());

        assertThat(materialOpt.isPresent()).isTrue();
        assertThat(materialOpt.get().getMaterialName()).isEqualTo("Curso Avançado em Linguagem LUA");
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar material com ID da pessoa inexistente")
    void findByIdPersonAndMaterialCode_nonExistingPerson_returnsFailure() {
        Long randomId = 9999L;
        Optional<MaterialModel> materialOpt = this.materialRepository.findByIdPersonAndMaterialCode(randomId, material.getMaterialCode());

        assertThat(materialOpt).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar material com código inexistente")
    void findByIdPersonAndMaterialCode_nonExistingCode_returnsFailure() {
        String materialCode = "?$)";
        Optional<MaterialModel> materialOpt = this.materialRepository.findByIdPersonAndMaterialCode(material.getIdPerson(), materialCode);

        assertThat(materialOpt).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar material com ID da pessoa e código inexistentes")
    void findByIdPersonAndMaterialCode_nonExistingPersonAndCode_returnsFailure() {
        Long randomId = 9999L;
        String materialCodeRandom = "?$#";
        Optional<MaterialModel> materialOpt = this.materialRepository.findByIdPersonAndMaterialCode(randomId, materialCodeRandom);

        assertThat(materialOpt).isEmpty();
    }


    // ------------------- Encontrar Material por Document -------------------


    @Test
    @DisplayName("Deve retornar sucesso ao buscar materiais com Documento da pessoa")
    void findByPersonDocument_existingDocument_returnsSuccess() {
        List<MaterialModel> materials = materialRepository.findByPersonDocument(person.getDocument());

        assertThat(materials).isNotEmpty();
        assertThat(materials).hasSize(1);
        assertThat(materials.get(0).getMaterialCode()).isEqualTo(material.getMaterialCode());
        assertThat(materials.get(0).getIdPerson()).isEqualTo(person.getIdPerson());
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar materiais com Documento inválido ou inexistente")
    void findByPersonDocument_nonExistingDocument_returnsFailure() {
        String randomDocument = ";bfe.lopefr";

        List<MaterialModel> materials = materialRepository.findByPersonDocument(randomDocument);

        assertThat(materials).isEmpty();
        assertThat(materials).hasSize(0);
    }

    // ------------------- Encontrar Material por Document E MaterialCode -------------------

    @Test
    @DisplayName("Deve retornar sucesso ao buscar materiais com Documento da pessoa e código do material existente associado a ela")
    void findByDocumentAndMaterialCode_existingDocumentAndCode_returnsSuccess() {
        Optional<MaterialModel> materials = materialRepository.findByDocumentAndMaterialCode(person.getDocument(), material.getMaterialCode());

        assertThat(materials.isPresent()).isTrue();
        assertThat(materials.get().getMaterialName()).isEqualTo("Curso Avançado em Linguagem LUA");
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar materiais com Documento inválido/inexistente, mesmo com código do material existente associado a ela")
    void findByDocumentAndMaterialCode_nonExistingDocument_returnsFailure() {

        String randomDocument = ";bfe.lopefr";
        Optional<MaterialModel> materials = materialRepository.findByDocumentAndMaterialCode(randomDocument, material.getMaterialCode());

        assertThat(materials).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar materiais com Documento da pessoa, com material inexisnte ou não associado a ela")
    void findByDocumentAndMaterialCode_nonExistingCode_returnsFailure() {
        String materialCode = "?$)";

        Optional<MaterialModel> materials = materialRepository.findByDocumentAndMaterialCode(person.getDocument(), materialCode);

        assertThat(materials).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar falha ao buscar materiais com Documento e Material Code inválidos ou inexistentes")
    void findByDocumentAndMaterialCode_nonExistingDocumentAndCode_returnsFailure() {
        String randomDocument = ";bfe.lopefr";
        String materialCode = "?$)";

        Optional<MaterialModel> materials = materialRepository.findByDocumentAndMaterialCode(randomDocument, materialCode);

        assertThat(materials).isEmpty();
    }
}
