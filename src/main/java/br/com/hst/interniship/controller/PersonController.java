package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.security.SecurityConfig;
import br.com.hst.interniship.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/person")
public class PersonController {

    private static final Logger logger = LoggerFactory.getLogger(PersonController.class);

    private final PersonService personService;

    @Autowired
    PersonRepository personRepository;

    @Autowired
    SecurityConfig securityConfig;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    // Inserir pessoa (/person/insert)
    @PostMapping("/insert")
    @Operation(summary = "Adiciona uma nova pessoa", description = "Adiciona uma nova pessoa na aplicação")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pessoa criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Inserção de dados inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado. O token não foi fornecido ou é inválido."),
            @ApiResponse(responseCode = "403", description = "Acesso negado. O usuário não tem permissão para realizar esta operação."),
            @ApiResponse(responseCode = "409", description = "Conflito. A pessoa inserida já existe no sistema"),
            @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    })
    public ResponseEntity<?> insert(@RequestBody @Valid PersonDTO personDTO) {
        String requestID = UUID.randomUUID().toString();
        logger.info("[RequestID: {}] Recebida requisição para cadastrar nova pessoa: {}", requestID, personDTO.name());


        if (personDTO.name() == null || personDTO.name().isBlank()) {
            logger.error("[RequestID: {}] Falha de validação: 'name' está vazio ou nulo.", requestID);
            return ResponseEntity.badRequest().body("Name é obrigatório");
        }
        if (personDTO.password() == null || personDTO.password().isBlank()) {
            logger.error("[RequestID: {}] Falha de validação: 'password' está vazio ou nulo.", requestID);
            return ResponseEntity.badRequest().body("Password é obrigatório");
        }
        if (personDTO.document() == null || personDTO.document().isBlank()) {
            logger.error("[RequestID: {}] Falha de validação: 'document' está vazio ou nulo.", requestID);
            return ResponseEntity.badRequest().body("Document é obrigatório");
        }

        if (personRepository.findByDocument(personDTO.document()).isPresent()) {
            logger.error("[RequestID: {}] Document já cadastrado: {}", requestID, personDTO.document());
            return ResponseEntity.badRequest().body("Document já cadastrado");
        }
        if (personRepository.findByName(personDTO.name()).isPresent()) {
            logger.error("[RequestID: {}] Name já cadastrado: {}", requestID, personDTO.name());
            return ResponseEntity.badRequest().body("Name já cadastrado");
        }

        try {
            PasswordEncoder passwordEncoder = securityConfig.passwordEncoder();

            PersonModel person = new PersonModel();
            person.setName(personDTO.name());
            person.setPassword(passwordEncoder.encode(personDTO.password()));
            person.setDocument(personDTO.document());
            person.setAge(personDTO.age());
            person.setOcupation(personDTO.ocupation());
            PersonModel saved = personService.save(person);

            logger.info("[RequestID: {}] Pessoa cadastrada com sucesso. ID: {}", requestID, saved.getIdPerson());
            return ResponseEntity.status(201).body(saved);
        } catch (Exception e) {
            logger.error("[RequestID: {}] Erro inesperado ao cadastrar pessoa. DTO: {}", requestID, personDTO.name(), e);
            return ResponseEntity.status(500).body("Erro interno ao cadastrar pessoa");
        }
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Atualiza dados de uma pessoa", description = "Atualiza os dados de uma pessoa já cadastrada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dados atualizados com sucesso."),
            @ApiResponse(responseCode = "400", description = "Dados inválidos no corpo da requisição."),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido."),
            @ApiResponse(responseCode = "403", description = "O usuário não possui permissão para atualizar os dados."),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada com as informações inseridas."),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a atualização.")
    })
    public ResponseEntity<?> update(
            @Parameter(name = "id", description = "ID da pessoa", example = "135")
            @PathVariable Long id, @RequestBody @Valid PersonModel personModel) {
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
    @Operation(summary = "Requisição de pessoas", description = "Lista as pessoas com base no documento inserido")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso"),
            @ApiResponse(responseCode = "204", description = "Nenhuma pessoa foi encontrada com o documento fornecido."),
            @ApiResponse(responseCode = "400", description = "Parâmetros inválidos no corpo da requisição."),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido."),
            @ApiResponse(responseCode = "403", description = "O usuário não possui permissão para realizar consultas."),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a consulta.")
    })
    public ResponseEntity<?> getByDocument(
            @Parameter(name = "document", description = "Documento da pessoa", example = "12345678900")
            @PathVariable String document) {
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
    @Operation(summary = "Deleta uma pessoa pelo ID", description = "Exclui uma pessoa já cadastrada com base em seu ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Pessoa excluído com sucesso."),
            @ApiResponse(responseCode = "400", description = "Parâmetro ou requisição inválida."),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido."),
            @ApiResponse(responseCode = "403", description = "O usuário não possui a permissão para excluir uma pessoa."),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada pelo ID informado."),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a exclusão da pessoa.")
    })
    public ResponseEntity<?> delete(
            @Parameter(name = "id", description = "ID da pessoa", example = "135")
            @PathVariable Long id) {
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
