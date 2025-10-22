package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.*;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PersonServiceTest {

    @Autowired
    private PersonService personService;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private MaterialRepository materialRepository;
    @MockBean
    private AuditoryProducer auditoryProducer;

    @Nested
    @DisplayName("Testes do endpoint /insert")
    public class InsertTests {

        @Test
        @DisplayName("Deve retornar erro quando requestID é nulo")
        void insert_requestIdNull_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO(null, personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID está vazio")
        void insert_requestIdEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID excede tamanho máximo")
        void insert_requestIdTooLong_returnsError() {
            String longRequestId = "R".repeat(33);
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO(longRequestId, personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome é nulo")
        void insert_nameNull_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", null, 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-name-null", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome está vazio")
        void insert_nameEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-name-empty", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome excede o tamanho máximo")
        void insert_nameTooLong_returnsError() {
            String longName = "A".repeat(33);
            PersonDTO personDTO = new PersonDTO("11122233344", longName, 21, "DEV", null);
            PersonRequestDTO request = new PersonRequestDTO("req-name-long", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade é nula")
        void insert_ageNull_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", null, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-null", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade é negativa")
        void insert_ageNegative_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "Carlos Silva", -5, "Analista", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-negative", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade é vazia")
        void insert_ageEmpty_returnsError(){
            PersonDTO personDTO = new PersonDTO("11122233344", "Carlos Silva", null,"DEV", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-empty", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade ultrapassa máximo permitido")
        void insert_ageTooHigh_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "Carlos Silva", 150, "Analista", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-high", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document é nulo")
        void insert_documentNull_returnsError() {
            PersonDTO personDTO = new PersonDTO(null, "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-null", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document está vazio")
        void insert_documentEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-empty", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document é negativo")
        void insert_documentNegative_returnsError() {
            PersonDTO personDTO = new PersonDTO("-12345678900", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-negative", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document excede tamanho máximo")
        void insert_documentTooLong_returnsError() {
            String longDoc = "1".repeat(33);
            PersonDTO personDTO = new PersonDTO(longDoc, "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-long", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation é nulo")
        void insert_ocupationNull_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, null, null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-null", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation está vazio")
        void insert_ocupationEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, "", null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-empty", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando ocupation excede tamanho máximo")
        void insert_ocupationTooLong_returnsError() {
            String longOcup = "A".repeat(33);
            PersonDTO personDTO = new PersonDTO("11122233344", "João Silva", 30, longOcup, null);
            PersonRequestDTO request = new PersonRequestDTO("req-ocup-long", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Deve inserir pessoa com sucesso")
        void insert_success_returnsOk() {
            PersonDTO personDTO = new PersonDTO("22233344455", "Mariana Silva", 32, "Gerente", null);
            PersonRequestDTO request = new PersonRequestDTO("req-insert", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve impedir inserir pessoa com documento duplicado")
        void insert_duplicateDocument_returnsError() {
            PersonDTO personDTO = new PersonDTO("33344455566", "Paulo Silva", 28, "Dev", null);
            personService.addPerson(new PersonRequestDTO("req1", personDTO));
            ResponseEntity<Map<String, Object>> response = personService.addPerson(new PersonRequestDTO("req2", personDTO));

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.PERSON_AlreadyExists.getCode());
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
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID está vazio")
        void update_requestIdEmpty_returnsError() {
            PersonDTO personDTO = new PersonDTO("12345678900", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("", personDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando requestID excede o tamanho")
        void update_requestIdTooLong_returnsError() {
            String longRequestId = "A".repeat(33);
            PersonDTO personDTO = new PersonDTO("12345678900", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO(longRequestId, personDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);
        }

        @Test
        @DisplayName("Deve retornar erro quando document é nulo")
        void update_documentNull_returnsError() {
            PersonDTO updateDTO = new PersonDTO(null, "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-null", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando document está vazio")
        void update_documentEmpty_returnsError() {
            PersonDTO updateDTO = new PersonDTO("", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-empty", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("deve retornar erro quando document excede o tamanho")
        void update_documentTooLong_returnsError() {
            String longDoc = "1".repeat(33);
            PersonDTO updateDTO = new PersonDTO(longDoc, "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-long", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("deve retornar erro quando o document for negativo ")
        void update_documentNegative_returnsError() {
            PersonDTO updateDTO = new PersonDTO("-12345678900", "João Silva", 32,"DEV", null);
            PersonRequestDTO request = new PersonRequestDTO("req-doc-negative", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);
            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome é nulo")
        void update_nameNull_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678900", null, 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-name-null", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando nome está vazio")
        void update_nameEmpty_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678900", "", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-name-empty", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("deve retornar erro quando nome excede o tamanho")
        void update_nameTooLong_returnsError() {
            String longName = "A".repeat(33);
            PersonDTO updateDTO = new PersonDTO("12345678900", longName, 21, "DEV", null);
                    PersonRequestDTO request = new PersonRequestDTO("req-name-long", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade é nula")
        void update_ageNull_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", null, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-null", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade negativa")
        void update_ageNegative_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", -5, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-negative", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando idade ultrapassa máximo permitido")
        void update_ageTooHigh_returnsError() {
            PersonDTO updateDTO = new PersonDTO("12345678901", "Carlos Silva", 150, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-age-high", updateDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve atualizar pessoa com sucesso")
        void update_success_returnsOk() {
            PersonDTO personDTO = new PersonDTO("44455566677", "Lucas Silva", 40, "Gerente", null);
            personService.addPerson(new PersonRequestDTO("req-insert", personDTO));

            PersonDTO updateDTO = new PersonDTO("44455566677", "Lucas Silva Atualizado", 41, "Gerente", null);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(new PersonRequestDTO("req-update", updateDTO));

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro ao atualizar documento inexistente e retornar campos esperados")
        void update_documentNotFound_returnsError() {
            PersonDTO updateDTO = new PersonDTO("00011122233", "Nome Inexistente", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO("req-update-nonexistent", updateDTO);


            ResponseEntity<Map<String, Object>> response = personService.updatePerson(request);
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("requestID")).isEqualTo("req-update-nonexistent");
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_NotFound.getCode());
            assertThat(response.getBody().get("returnDescription")).isEqualTo(OperationCode.PERSON_NotFound.getDescription());
        }


        @Test
        @DisplayName("Deve atualizar dt_last_update corretamente e retornar resposta com campos esperados")
        void update_dtLastUpdate_changesAndReturnsExpectedFields() throws InterruptedException {
            PersonDTO original = new PersonDTO("77788899900", "Marcos Silva", 33, "Supervisor", null);
            personService.addPerson(new PersonRequestDTO("req-insert-dt", original));

            PersonModel personBefore = personRepository.findByDocument(original.document()).orElseThrow();
            LocalDateTime dtBefore = personBefore.getDt_last_update();

            Thread.sleep(1000);

            PersonDTO updatedDTO = new PersonDTO("77788899900", "Marcos Silva Atualizado", 34, "Supervisor", null);
            PersonRequestDTO requestUpdate = new PersonRequestDTO("req-update-dt", updatedDTO);
            ResponseEntity<Map<String, Object>> response = personService.updatePerson(requestUpdate);

            PersonModel personAfter = personRepository.findByDocument(original.document()).orElseThrow();
            LocalDateTime dtAfter = personAfter.getDt_last_update();

            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode"))
                    .isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
            assertTrue(dtAfter.isAfter(dtBefore));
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
        @DisplayName("Deve retornar erro quando requestID excede o tamanho")
        void delete_requestIdTooLong_returnsError() {
            String longRequestId = "A".repeat(33);
            PersonDTO personDTO = new PersonDTO("12345678900", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO(longRequestId, personDTO);
            ResponseEntity<Map<String, Object>> response = personService.deletePerson(longRequestId, personDTO.document());
        }
        @Test
        @DisplayName("Deve retornar erro quando documento inválido")
        void delete_documentInvalid_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.deletePerson("req-delete", "-123");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é nulo")
        void delete_documentNull_returnsError(){
            ResponseEntity<Map<String, Object>> response = personService.deletePerson("req-delete", null);
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }
        @Test
        @DisplayName("deve retornar erro quando document excede o tamanho")
        void delete_documentTooLong_returnsError() {
            String longDoc = "1".repeat(33);
            PersonDTO updateDTO = new PersonDTO(longDoc, "João Silva", 30, "Dev", null);
            @NotNull(message = "Person é obrigatório") @Valid PersonDTO deleteDTO = null;
            PersonRequestDTO request = new PersonRequestDTO("req-doc-long", deleteDTO);
            ResponseEntity<Map<String, Object>> response = personService.deletePerson("req-delete", longDoc);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("deve retornar erro quando document é negativo")
        void delete_documentNegative_returnsError() {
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
        @DisplayName("Deve retornar erro quando requestID excede o tamanho")
        void get_requestIdTooLong_returnsError() {
            String longRequestId = "A".repeat(33);
            PersonDTO personDTO = new PersonDTO("12345678900", "João Silva", 30, "Dev", null);
            PersonRequestDTO request = new PersonRequestDTO(longRequestId, personDTO);
            ResponseEntity<Map<String, Object>> response = personService.getPerson(longRequestId, personDTO.document());
        }
        @Test
        @DisplayName("Deve retornar erro quando documento inválido")
        void get_documentInvalid_returnsError() {
            ResponseEntity<Map<String, Object>> response = personService.getPerson("req-get", "-123");
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
        }

        @Test
        @DisplayName("Deve retornar erro quando documento é nulo")
        void get_documentNull_returnsError (){
            ResponseEntity<Map<String, Object>> response = personService.getPerson("req-get", null);
            assertNotNull(response.getBody());
            assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
        }

        @Test
        @DisplayName("deve retornar erro quando document excede o tamanho")
        void get_documentTooLong_returnsError() {
            String longDoc = "1".repeat(33);
            PersonDTO updateDTO = new PersonDTO(longDoc, "João Silva", 30, "Dev", null);
            @NotNull(message = "Person é obrigatório") @Valid PersonDTO getDTO = null;
            PersonRequestDTO request = new PersonRequestDTO("req-doc-long", getDTO);
            ResponseEntity<Map<String, Object>> response = personService.getPerson("req-get", longDoc);

            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Deve retornar erro quando o document é negativo")
        void get_documentNegative_returnsError() {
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
