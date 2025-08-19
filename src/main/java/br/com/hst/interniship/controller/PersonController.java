package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.service.PersonService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/person")
public class PersonController {

    private static final Logger logger = LoggerFactory.getLogger(PersonController.class);

    private final PersonService personService;

    @Autowired
    private PersonRepository personRepository;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    // Inserir pessoa (/person/insert)
    @PostMapping("/insert")
    public ResponseEntity<?> insert(@RequestBody @Valid PersonModel personModel) {
        String requestID = UUID.randomUUID().toString();
        logger.info("[RequestID: {}] Recebida requisição para cadastrar nova pessoa: {}", requestID, personModel.getName());


        if (personModel.getName() == null || personModel.getName().isBlank()) {
            logger.error("[RequestID: {}] Falha de validação: 'name' está vazio ou nulo.", requestID);
            return ResponseEntity.badRequest().body("Name é obrigatório");
        }
        if (personModel.getPassword() == null || personModel.getPassword().isBlank()) {
            logger.error("[RequestID: {}] Falha de validação: 'password' está vazio ou nulo.", requestID);
            return ResponseEntity.badRequest().body("Password é obrigatório");
        }
        if (personModel.getDocument() == null || personModel.getDocument().isBlank()) {
            logger.error("[RequestID: {}] Falha de validação: 'document' está vazio ou nulo.", requestID);
            return ResponseEntity.badRequest().body("Document é obrigatório");
        }

        if (personRepository.findByDocument(personModel.getDocument()).isPresent()) {
            logger.error("[RequestID: {}] Document já cadastrado: {}", requestID, personModel.getDocument());
            return ResponseEntity.badRequest().body("Document já cadastrado");
        }
        if (personRepository.findByName(personModel.getName()).isPresent()) {
            logger.error("[RequestID: {}] Name já cadastrado: {}", requestID, personModel.getName());
            return ResponseEntity.badRequest().body("Name já cadastrado");
        }

        try {
            PersonModel saved = personService.save(personModel);
            logger.info("[RequestID: {}] Pessoa cadastrada com sucesso. ID: {}", requestID, saved.getIdPerson());
            return ResponseEntity.status(201).body(saved);
        } catch (Exception e) {
            logger.error("[RequestID: {}] Erro inesperado ao cadastrar pessoa. DTO: {}", requestID, personModel, e);
            return ResponseEntity.status(500).body("Erro interno ao cadastrar pessoa");
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody @Valid PersonModel personModel) {
        String requestID = UUID.randomUUID().toString();
        logger.info("[RequestID: {}] Recebida requisição para atualizar pessoa com ID: {}", requestID, id);

        try {
            Optional<PersonModel> existingOpt = personRepository.findById(id);
            if (existingOpt.isEmpty()) {
                logger.warn("[RequestID: {}] Pessoa não encontrada para ID: {}", requestID, id);
                return ResponseEntity.notFound().build();
            }

            if (personModel.getDocument() != null && !personModel.getDocument().isBlank()) {
                Optional<PersonModel> byDoc = personRepository.findByDocument(personModel.getDocument());
                if (byDoc.isPresent() && !byDoc.get().getIdPerson().equals(id)) {
                    logger.error("[RequestID: {}] Document em conflito para ID: {} -> document: {}", requestID, id, personModel.getDocument());
                    return ResponseEntity.badRequest().body("Document já vinculado a outra pessoa");
                }
            }
            if (personModel.getName() != null && !personModel.getName().isBlank()) {
                Optional<PersonModel> byName = personRepository.findByName(personModel.getName());
                if (byName.isPresent() && !byName.get().getIdPerson().equals(id)) {
                    logger.error("[RequestID: {}] Name em conflito para ID: {} -> name: {}", requestID, id, personModel.getName());
                    return ResponseEntity.badRequest().body("Name já vinculado a outra pessoa");
                }
            }

            PersonModel updated = personService.update(id, personModel);
            logger.info("[RequestID: {}] Pessoa com ID: {} atualizada com sucesso.", requestID, id);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            logger.error("[RequestID: {}] Erro ao atualizar pessoa. ID: {} DTO: {}", requestID, id, personModel, e);
            return ResponseEntity.status(500).body("Erro interno ao atualizar pessoa");
        }
    }

    @GetMapping("/get/document/{document}")
    public ResponseEntity<?> getByDocument(@PathVariable String document) {
        String requestID = UUID.randomUUID().toString();
        logger.info("[RequestID: {}] Recebida requisição para buscar pessoa pelo documento: {}", requestID, document);

        try {
            Optional<PersonModel> personOpt = personRepository.findByDocument(document);
            if (personOpt.isEmpty()) {
                logger.warn("[RequestID: {}] Nenhuma pessoa encontrada com documento: {}", requestID, document);
                return ResponseEntity.notFound().build();
            }
            logger.info("[RequestID: {}] Pessoa encontrada para o documento: {}", requestID, document);
            return ResponseEntity.ok(personOpt.get());
        } catch (Exception e) {
            logger.error("[RequestID: {}] Erro ao buscar pessoa por documento: {}", requestID, document, e);
            return ResponseEntity.status(500).body("Erro interno ao buscar pessoa");
        }
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        String requestID = UUID.randomUUID().toString();
        logger.info("[RequestID: {}] Recebida requisição para deletar pessoa com ID: {}", requestID, id);

        try {
            if (personRepository.findById(id).isEmpty()) {
                logger.warn("[RequestID: {}] Pessoa não encontrada para exclusão. ID: {}", requestID, id);
                return ResponseEntity.notFound().build();
            }

            personService.deleteById(id);
            logger.info("[RequestID: {}] Pessoa com ID: {} deletada com sucesso.", requestID, id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("[RequestID: {}] Erro ao deletar pessoa. ID: {}", requestID, id, e);
            return ResponseEntity.status(500).body("Erro interno ao deletar pessoa");
        }
    }

}
