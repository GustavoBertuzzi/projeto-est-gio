package br.com.hst.interniship.internishipserviceteste;

import br.com.hst.interniship.EstagioEmissorTrProjectApplication;
import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.service.PersonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.Optional;
import java.time.LocalDateTime;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.repository.MaterialRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = EstagioEmissorTrProjectApplication.class)
@ActiveProfiles("test")
public class PersonServiceH2Test {

    @Autowired
    private PersonService personService;

    @Autowired
    private PersonRepository personRepository;

    @BeforeEach
    void limparBanco() {
        personRepository.deleteAll();
    }

    @Autowired
    private MaterialRepository materialRepository;

    @Test
    @DisplayName("Deve retornar ARGUMENT_NullOrEmpty quando requestId ausente")
    void insert_requestIdAusente_retornaArgumentNullOrEmpty() {
        PersonDTO dto = new PersonDTO("111","Nome",25,"Dev", null);
        PersonRequestDTO req = new PersonRequestDTO(null, dto);
        ResponseEntity<Map<String,Object>> resp = personService.addPerson(req);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
    }

    @Test
    @DisplayName("Deve retornar INVALID_RequestValue quando nome está vazio")
    void insert_nomeVazio_retornaInvalidRequest() {
        PersonDTO dto = new PersonDTO("112","",25,"Dev", null);
        PersonRequestDTO req = new PersonRequestDTO("r-empty", dto);
        ResponseEntity<Map<String,Object>> resp = personService.addPerson(req);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar INVALID_RequestValue quando documento excede tamanho")
    void insert_documentoExcede_retornaInvalidRequest() {
        String longDoc = "9".repeat(40);
        PersonDTO dto = new PersonDTO(longDoc,"Nome",25,"Dev", null);
        PersonRequestDTO req = new PersonRequestDTO("r-size", dto);
        ResponseEntity<Map<String,Object>> resp = personService.addPerson(req);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve retornar INVALID_RequestValue quando idade é negativa")
    void insert_idadeNegativa_retornaInvalidRequest() {
        PersonDTO dto = new PersonDTO("113","Nome", -5, "Dev", null);
        PersonRequestDTO req = new PersonRequestDTO("r-neg", dto);
        ResponseEntity<Map<String,Object>> resp = personService.addPerson(req);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.INVALID_RequestValue.getCode());
    }

    @Test
    @DisplayName("Deve impedir inserir pessoa com código já existente")
    void insert_duplicate_retornaPessoaJaExiste() {
        PersonRequestDTO request = createValidPersonRequest();
        ResponseEntity<Map<String,Object>> r1 = personService.addPerson(request);
        assertThat(r1.getStatusCode()).isEqualTo(HttpStatus.OK);
        ResponseEntity<Map<String,Object>> r2 = personService.addPerson(request);
        assertThat(r2.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(r2.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_AlreadyExists.getCode());
    }

    // --- Update tests ---
    @Test
    @DisplayName("Deve retornar ARGUMENT_NullOrEmpty ao atualizar quando requestId ausente")
    void update_requestIdAusente_retornaArgument() {
        PersonDTO dto = new PersonDTO("200","Nome",20,"Dev", null);
        PersonRequestDTO req = new PersonRequestDTO(null, dto);
        ResponseEntity<Map<String,Object>> resp = personService.updatePerson(req);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.ARGUMENT_NullOrEmpty.getCode());
    }

    @Test
    @DisplayName("Deve atualizar pessoa e modificar dt_last_update")
    void update_sucesso_alteraDtLastUpdate() throws InterruptedException {
        // inserir
        PersonRequestDTO request = createValidPersonRequest();
        personService.addPerson(request);
        Optional<PersonModel> pOpt = personRepository.findByDocument("12345678901");
        assertThat(pOpt).isPresent();
        PersonModel p = pOpt.get();
        LocalDateTime before = p.getDtLastUpdate();

        // aguardar 1s e atualizar
        Thread.sleep(1000);
        PersonDTO upd = new PersonDTO("12345678901","João Updated",31,"Desenvolvedor", null);
        PersonRequestDTO reqUpd = new PersonRequestDTO("req-upd", upd);
        ResponseEntity<Map<String,Object>> resp = personService.updatePerson(reqUpd);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        Optional<PersonModel> after = personRepository.findByDocument("12345678901");
        assertThat(after).isPresent();
        assertThat(after.get().getDtLastUpdate()).isAfter(before);
    }

    @Test
    @DisplayName("Deve retornar PERSON_NotFound ao atualizar documento inexistente")
    void update_documentoInexistente_retornaNotFound() {
        PersonDTO dto = new PersonDTO("99999","X",40,"Dev", null);
        PersonRequestDTO req = new PersonRequestDTO("r-up-nf", dto);
        ResponseEntity<Map<String,Object>> resp = personService.updatePerson(req);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    // --- Delete tests ---
    @Test
    @DisplayName("Deve remover pessoa com sucesso")
    void delete_sucesso() {
        PersonRequestDTO request = createValidPersonRequest();
        personService.addPerson(request);
        ResponseEntity<Map<String,Object>> resp = personService.deletePerson("req-del","12345678901");
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
    }

    @Test
    @DisplayName("Deve retornar PERSON_NotFound ao deletar documento inexistente")
    void delete_inexistente_retornaNotFound() {
        ResponseEntity<Map<String,Object>> resp = personService.deletePerson("req-del-nf","0000");
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    @Test
    @DisplayName("Deve impedir exclusão quando pessoa tem materiais relacionados")
    void delete_comMaterial_retornaPessoaHasMaterial() {
        PersonRequestDTO request = createValidPersonRequest();
        personService.addPerson(request);
        Optional<PersonModel> pOpt = personRepository.findByDocument("12345678901");
        assertThat(pOpt).isPresent();
        PersonModel p = pOpt.get();

        // salvar material referenciando idPerson
        MaterialModel m = new MaterialModel();
        m.setIdPerson(p.getId());
        m.setMaterialCode("M01");
        m.setMaterialName("Mat");
        m.setSource("SRC");
        materialRepository.save(m);

        ResponseEntity<Map<String,Object>> resp = personService.deletePerson("req-del-mat","12345678901");
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_HAS_MATERIAL.getCode());
    }

    // --- Get tests ---
    @Test
    @DisplayName("Deve retornar pessoa desejada no get")
    void get_sucesso() {
        PersonRequestDTO request = createValidPersonRequest();
        personService.addPerson(request);
        ResponseEntity<Map<String,Object>> resp = personService.getPerson("req-get","12345678901");
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
    }

    @Test
    @DisplayName("Deve retornar PERSON_NotFound no get quando documento inexistente")
    void get_inexistente_retornaNotFound() {
        ResponseEntity<Map<String,Object>> resp = personService.getPerson("req-get-nf","0000");
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody().get("operationCode")).isEqualTo(OperationCode.PERSON_NotFound.getCode());
    }

    @Test
    @DisplayName("Deve retornar sucesso ao inserir pessoa com todos os campos válidos")
    void addPerson_camposValidos_retornaSucesso() {
        PersonRequestDTO request = createValidPersonRequest();
        ResponseEntity<Map<String, Object>> response = personService.addPerson(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("operationCode")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        assertThat(response.getBody().get("returnDescription")).isEqualTo(OperationCode.SUCCESSFUL_Operation.getDescription());
        assertThat(response.getBody().get("requestID")).isEqualTo("test-request-id");

        Optional<PersonModel> savedPerson = personRepository.findByDocument("12345678901");
        assertThat(savedPerson.isPresent()).isTrue();
        assertThat(savedPerson.get().getName()).isEqualTo("João da Silva");
        assertThat(savedPerson.get().getAge()).isEqualTo(30);
        assertThat(savedPerson.get().getOcupation()).isEqualTo("Desenvolvedor");
    }

    private PersonRequestDTO createValidPersonRequest() {
        PersonDTO personDTO = new PersonDTO("12345678901", "João da Silva", 30, "Desenvolvedor", null);
        return new PersonRequestDTO("test-request-id", personDTO);
    }
}
