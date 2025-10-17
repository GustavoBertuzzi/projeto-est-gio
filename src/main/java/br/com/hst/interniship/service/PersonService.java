package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.exception.ResourceNotFoundException;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PersonService {

    private static final Logger log = LoggerFactory.getLogger(PersonService.class);
    private final PersonRepository repository;
    private final AuditoryProducer auditoryProducer;
    private final Validator validator;

    public PersonService(PersonRepository repository, AuditoryProducer auditoryProducer) {
        this.repository = repository;
        this.auditoryProducer = auditoryProducer;

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    public ResponseEntity<Map<String, Object>> addPerson(PersonRequestDTO request) {
        String requestID = request.requestID();
        PersonDTO dto = request.person();

        if (dto.document() == null || dto.document().isBlank()) {
            return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }

        Set<ConstraintViolation<PersonDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);
        }

        try {
            Optional<PersonModel> existing = repository.findByDocument(dto.document());
            if (existing.isPresent()) {
                return buildOperationCodeResponse(requestID, OperationCode.PERSON_AlreadyExists);
            }

            PersonModel person = new PersonModel(dto.name(), dto.document(), dto.age(), dto.ocupation());
            repository.save(person);

            sendAudit(requestID, request, person);

            return buildOperationCodeResponse(requestID, OperationCode.SUCCESSFUL_Operation);
        } catch (Exception e) {
            log.error("Erro interno ao adicionar pessoa", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> updatePerson(PersonRequestDTO request) {
        String requestID = request.requestID();
        PersonDTO dto = request.person();

        if (dto.document() == null || dto.document().isBlank()) {
            return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }

        Set<ConstraintViolation<PersonDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);
        }

        try {
            PersonModel person = repository.findByDocument(dto.document())
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found at database"));

            person.setName(dto.name());
            person.setAge(dto.age());
            person.setOcupation(dto.ocupation());
            repository.save(person);

            sendAudit(requestID, request, person);

            return buildOperationCodeResponse(requestID, OperationCode.SUCCESSFUL_Operation);
        } catch (ResourceNotFoundException e) {
            return buildOperationCodeResponse(requestID, OperationCode.PERSON_NotFound);
        } catch (Exception e) {
            log.error("Erro interno ao atualizar pessoa", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> deletePerson(String requestID, String document) {
        if (requestID == null || requestID.isBlank() || document == null || document.isBlank()) {
            return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }

        try {
            PersonModel person = repository.findByDocument(document)
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found at database"));

            repository.delete(person);
            sendAudit(requestID, document, null);

            return buildOperationCodeResponse(requestID, OperationCode.SUCCESSFUL_Operation);
        } catch (ResourceNotFoundException e) {
            return buildOperationCodeResponse(requestID, OperationCode.PERSON_NotFound);
        } catch (Exception e) {
            log.error("Erro interno ao deletar pessoa", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> getPerson(String requestID, String document) {
        if (requestID == null || requestID.isBlank() || document == null || document.isBlank()) {
            return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }

        try {
            PersonModel person = repository.findByDocument(document)
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found at database"));

            sendAudit(requestID, document, person);

            return ResponseEntity.ok(buildGetResponseWithRequestID(requestID, person));
        } catch (ResourceNotFoundException e) {
            return buildOperationCodeResponse(requestID, OperationCode.PERSON_NotFound);
        } catch (Exception e) {
            log.error("Erro interno ao buscar pessoa", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> buildOperationCodeResponse(String requestID, OperationCode opCode) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("requestID", requestID);
        map.put("operationCode", opCode.getCode());
        map.put("returnDescription", opCode.getDescription());
        return ResponseEntity.status(opCode.getHttpStatus()).body(map);
    }

    private Map<String, Object> buildGetResponseWithRequestID(String requestID, PersonModel person) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("requestID", requestID);
        response.put("operationCode", OperationCode.SUCCESSFUL_Operation.getCode());
        response.put("returnDescription", OperationCode.SUCCESSFUL_Operation.getDescription());

        Map<String, Object> returnObject = new LinkedHashMap<>();
        Map<String, Object> personMap = new LinkedHashMap<>();
        personMap.put("ocupation", person.getOcupation());
        personMap.put("document", person.getDocument());
        personMap.put("name", person.getName());
        personMap.put("age", person.getAge());

        returnObject.put("person", personMap);
        response.put("returnObject", returnObject);

        return response;
    }

    private void sendAudit(String requestID, Object requestOrDto, PersonModel person) {
        try {
            Object dtoSafe = requestOrDto != null ? requestOrDto : new Object();
            RabbitMQDTO auditMessage = new RabbitMQDTO("admin", requestID, dtoSafe, person, LocalDateTime.now());
            auditoryProducer.sendAuditory(auditMessage);
        } catch (Exception rabbitEx) {
            log.warn("RabbitMQ indisponível, auditoria não enviada: {}", rabbitEx.getMessage(), rabbitEx);
        }
    }
}
