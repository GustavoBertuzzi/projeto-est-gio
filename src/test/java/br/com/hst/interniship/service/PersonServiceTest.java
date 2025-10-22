package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.*;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class PersonServiceTest {
    @Autowired
    private PersonService personService;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private MaterialRepository materialRepository;

    @Nested
    @DisplayName("Testes do endpoint /insert")
    public class InsertTests {

        @Test
        @DisplayName("Deve retornar erro quando requestID é nulo")
        void insert_requestIdNull_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO(null, personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID está vazio")
        void insert_requestIdEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome excede tamanho máximo")
        void insert_nameTooLong_returnsError() {
            String longName = "A".repeat(33);
            PersonDTO personDTO = new PersonDTO("11122233344", longName, 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req1", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade é negativa")
        void insert_ageNegative_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "Carlos Silva", -5, "Analista", null);
            PersonRequestDTO request = new PersonRequestDTO("req2", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade ultrapassa máximo permitido")
        void insert_ageTooHigh_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "Carlos Silva", 150, "Analista", null);
            PersonRequestDTO request = new PersonRequestDTO("req3", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document é nulo")
        void insert_documentNull_returnsError() {
            PersonDTO personDTO = new PersonDTO(null, "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-null", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document está vazio")
        void insert_documentEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-empty", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document excede tamanho máximo")
        void insert_documentTooLong_returnsError() {
            String longDoc = "1".repeat(33);
            PersonDTO personDTO = new PersonDTO(longDoc, "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-long", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation é nulo")
        void insert_ocupationNull_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, null, null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-null", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation está vazio")
        void insert_ocupationEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, "", null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-empty", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation excede tamanho máximo")
        void insert_ocupationTooLong_returnsError() {
            String longOcup = "A".repeat(33);
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, longOcup, null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-long", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve inserir pessoa com sucesso")
        void insert_success_returnsOk() {
            PersonDTO personDTO = new PersonDTO("22233344455", "Mariana Silva", 32, "Gerente", null);
            PersonRequestDTO request = new PersonRequestDTO("req-insert", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve impedir inserir pessoa com documento duplicado")
        void insert_duplicateDocument_returnsError() {
            PersonDTO personDTO = new PersonDTO("33344455566", "Paulo Silva", 28, "Dev", null);
            personService.addPerson(new PersonRequestDTO("req1", personDTO));
            ResponseEntity<Map<String, Object>> response = personService.addPerson(new PersonRequestDTO("req2", personDTO));

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_AlreadyExists.getCode());
        }
    }


    @Nested
    @DisplayName("Testes do endpoint /update")
    public class UpdateTests {

        @Test
        @DisplayName("Deve retornar erro quando requestID é nulo")
        void update_requestIdNull_returnsError() {
            PersonDTO personDTO = new PersonDTO("12345678900", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO(null, personDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID está vazio")
        void update_requestIdEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("12345678900", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document é nulo")
        void update_documentNull_returnsError() {
            PersonDTO updateDTO = new PersonDTO(null, "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-null", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document está vazio")
        void update_documentEmpty_returnsError() {
            PersonDTO updateDTO = new PersonDTO("", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-empty", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome é nulo")
        void update_nameNull_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678900", null, 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-name-null", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome excede tamanho máximo")
        void update_nameTooLong_returnsError() {
            String longName = "A".repeat(33);
            PersonDTO updateDTO = new PersonDTO("12345678900", longName, 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-name-long", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade é negativa")
        void update_ageNegative_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", -5, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-negative", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade ultrapassa máximo permitido")
        void update_ageTooHigh_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", 150, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-high", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation é nulo")
        void update_ocupationNull_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", 30, null, null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-null", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation está vazio")
        void update_ocupationEmpty_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", 30, "", null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-empty", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation excede tamanho máximo")
        void update_ocupationTooLong_returnsError() {
            String longOcup = "A".repeat(33);
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", 30, longOcup, null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-long", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando pessoa não existe")
        void update_documentNotFound_returnsError() {
            PersonDTO updateDTO = new PersonDTO("99988877761", "Pessoa Inexistente", 40, "Analista", null);
            PersonRequestDTO request = new PersonRequestDTO("req-update-notfound", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.PERSON_NotFound.getCode());
        }

        @Test
        @DisplayName("Deve atualizar pessoa com sucesso")
        void update_success_returnsOk() {
            PersonDTO original = new PersonDTO("55566677788", "Ana Lima", 35, "Gerente", null);
            personService.addPerson(new PersonRequestDTO("req-insert", original));

            PersonDTO updateDTO = new PersonDTO("55566677788", "Ana Lima Souza", 36, "Gerente Sênior", null);
            PersonRequestDTO request = new PersonRequestDTO("req-update-success", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }
    }




    @Nested
    @DisplayName("Testes do endpoint /delete")
    public class DeleteTests {

        @Test
        @DisplayName("Deve retornar erro quando requestID é nulo")
        void delete_requestIdNull_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.deletePerson(null, "12345678901");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID está vazio")
        void delete_requestIdEmpty_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.deletePerson("", "12345678901");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento inválido")
        void delete_documentInvalid_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.deletePerson("req-delete", "-123");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve deletar pessoa com sucesso")
        void delete_success_returnsOk() {
            PersonDTO personDTO = new PersonDTO("77788899900", "Roberto Lima", 38, "Engenheiro", null);
            personService.addPerson(new PersonRequestDTO("req-insert", personDTO));
            ResponseEntity<Map<String, Object>> response = personService.deletePerson("req-delete", personDTO.document());

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve impedir exclusão de pessoa com materiais relacionados")
        void delete_withMaterials_returnsError() {
            PersonDTO personDTO = new PersonDTO("88899900011", "Patricia Moraes", 30, "Técnica", null);
            personService.addPerson(new PersonRequestDTO("req-insert", personDTO));

            PersonModel personModel = personRepository
                    .findByDocument(personDTO.document())
                    .orElseThrow(() -> new RuntimeException("Pessoa não encontrada"));

            MaterialModel material = new MaterialModel();
            material.setIdPerson(personModel.getIdPerson());
            material.setMaterialCode("C01");
            material.setMaterialName("Capacete");
            material.setSource("Teste");
            materialRepository.save(material);

            ResponseEntity<Map<String, Object>> response = personService.deletePerson("req-delete", personDTO.document());

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.PERSON_HAS_MATERIAL.getCode());

        }

        @Test
        @DisplayName("Deve retornar erro ao deletar documento inexistente")
        void delete_documentNotFound_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.deletePerson("req-delete", "00011122233");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_NotFound.getCode());
        }
    }

    @Nested
    @DisplayName("Testes do endpoint /get")
    public class GetTests {

        @Test
        @DisplayName("Deve retornar erro quando requestID é nulo")
        void get_requestIdNull_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.getPerson(null, "11122233344");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID está vazio")
        void get_requestIdEmpty_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.getPerson("", "11122233344");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento inválido")
        void get_documentInvalid_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.getPerson("req-get", "-123");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar pessoa correta")
        void get_success_returnsPerson() {
            PersonDTO personDTO = new PersonDTO("99988877766", "Marcos Lima", 42, "Analista", null);
            personService.addPerson(new PersonRequestDTO("req-insert", personDTO));

            ResponseEntity<Map<String, Object>> response = personService.getPerson("req-get", personDTO.document());
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro ao buscar documento inexistente")
        void get_documentNotFound_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.getPerson("req-get", "00099988877");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_NotFound.getCode());
        }
    }
}
