package br.com.hst.interniship.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.service.PersonService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/person")
public class PersonController {

    private final PersonService personService;

    private static final Logger log = LoggerFactory.getLogger(PersonController.class);

    // Injeção de dependência via construtor
    @Autowired
    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    // Realizar o cadastro de uma pessoa
    @PostMapping
    public ResponseEntity<Map<String, Object>> insert(@RequestBody @Valid PersonModel personModel) {
        String requestID = UUID.randomUUID().toString();
        log.info("[RequestID: {}] Recebida requisição para cadastrar nova pessoa: {}", requestID, personModel.getName());

        PersonModel savedPerson = personService.save(personModel);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Pessoa cadastrada com sucesso.");
        response.put("data", savedPerson);

        log.info("[RequestID: {}] Pessoa cadastrada com sucesso. ID: {}", requestID, savedPerson.getIdPerson());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Realizar o update de uma pessoa
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Long id, @RequestBody @Valid PersonModel personModel) {
        String requestID = UUID.randomUUID().toString();
        log.info("[RequestID: {}] Recebida requisição para atualizar pessoa com ID: {}", requestID, id);

        PersonModel updatedPerson = personService.update(id, personModel);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Pessoa atualizada com sucesso.");
        response.put("data", updatedPerson);

        log.info("[RequestID: {}] Pessoa com ID: {} atualizada com sucesso.", requestID, id);
        return ResponseEntity.ok(response);
    }

    // Realizar o get de uma pessoa pelo DOCUMENTO
    @GetMapping("/document/{document}")
    public ResponseEntity<PersonModel> getByDocument(@PathVariable String document) {
        String requestID = UUID.randomUUID().toString();
        log.info("[RequestID: {}] Recebida requisição para buscar pessoa pelo documento: {}", requestID, document);

        PersonModel person = personService.getByDocument(document);

        log.info("[RequestID: {}] Pessoa encontrada para o documento: {}", requestID, document);
        return ResponseEntity.ok(person);
    }

    // Realizar o get de uma pessoa pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<PersonModel> getById(@PathVariable Long id) {
        String requestID = UUID.randomUUID().toString();
        log.info("[RequestID: {}] Recebida requisição para buscar pessoa pelo ID: {}", requestID, id);
        PersonModel person = personService.findById(id);
        log.info("[RequestID: {}] Pessoa encontrada para o ID: {}", requestID, id);
        return ResponseEntity.ok(person);
    }

    // buscar todas as pessoas
    @GetMapping
    public ResponseEntity<List<PersonModel>> getAll() {
        String requestID = UUID.randomUUID().toString();
        log.info("[RequestID: {}] Recebida requisição para buscar todas as pessoas.", requestID);
        List<PersonModel> people = personService.findAll();
        log.info("[RequestID: {}] Encontradas {} pessoas.", requestID, people.size());
        return ResponseEntity.ok(people);
    }

    // Realizar o delete de uma pessoa
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        String requestID = UUID.randomUUID().toString();
        log.info("[RequestID: {}] Recebida requisição para deletar pessoa com ID: {}", requestID, id);
        personService.deleteById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Pessoa deletada com sucesso.");
        log.info("[RequestID: {}] Pessoa com ID: {} deletada com sucesso.", requestID, id);
        return ResponseEntity.ok(response);
    }
}
