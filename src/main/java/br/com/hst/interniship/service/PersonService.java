package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.exception.ResourceNotFoundException;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PersonService {

    private static final Logger log = LoggerFactory.getLogger(PersonService.class);

    private final PersonRepository repository;
    private final MaterialRepository materialRepository;
    private final AuditoryProducer auditoryProducer;
    private final Validator validator;

    public PersonService(PersonRepository repository,
                         MaterialRepository materialRepository,
                         AuditoryProducer auditoryProducer) {

        this.repository = repository;
        this.materialRepository = materialRepository;
        this.auditoryProducer = auditoryProducer;

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    public ResponseEntity<Map<String, Object>> addPerson(PersonRequestDTO request) {
        String requestID = extractRequestID(request);
        if (requestID == null) return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);

        PersonDTO dto = request.person();
        if (isInvalidDocument(dto.document()))
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);

        Set<ConstraintViolation<PersonDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty())
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);

        try {
            if (repository.findByDocument(dto.document()).isPresent())
                return buildOperationCodeResponse(requestID, OperationCode.PERSON_AlreadyExists);

            PersonModel person = new PersonModel(dto.name(), dto.document(), dto.age(), dto.ocupation());
            repository.save(person);
            sendAudit(requestID, request, person);

            return buildOperationCodeResponse(requestID, OperationCode.SUCCESSFUL_Operation);
        } catch (Exception e) {
            log.error("Internal error while adding person", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> updatePerson(PersonRequestDTO request) {
        String requestID = extractRequestID(request);
        if (requestID == null) return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);

        PersonDTO dto = request.person();
        if (isInvalidDocument(dto.document()))
            return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);

        Set<ConstraintViolation<PersonDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty())
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);

        try {
            PersonModel person = repository.findByDocument(dto.document())
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found in database"));

            person.setName(dto.name());
            person.setAge(dto.age());
            person.setOcupation(dto.ocupation());
            repository.save(person);

            sendAudit(requestID, request, person);
            return buildOperationCodeResponse(requestID, OperationCode.SUCCESSFUL_Operation);

        } catch (ResourceNotFoundException e) {
            return buildOperationCodeResponse(requestID, OperationCode.PERSON_NotFound);
        } catch (Exception e) {
            log.error("Internal error while updating person", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> deletePerson(String requestID, String document) {
        if (isInvalidRequest(requestID)) return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);
        if (isInvalidDocument(document)) return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);

        try {
            PersonModel person = repository.findByDocument(document)
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found in database"));

            if (!materialRepository.findByPersonDocument(document).isEmpty())
                return buildOperationCodeResponse(requestID, OperationCode.PERSON_HAS_MATERIAL);

            repository.delete(person);
            sendAudit(requestID, document, null);

            return buildOperationCodeResponse(requestID, OperationCode.SUCCESSFUL_Operation);

        } catch (ResourceNotFoundException e) {
            return buildOperationCodeResponse(requestID, OperationCode.PERSON_NotFound);
        } catch (Exception e) {
            log.error("Internal error while deleting person", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> getPerson(String requestID, String document) {
        if (isInvalidRequest(requestID)) return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);
        if (isInvalidDocument(document)) return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);

        try {
            PersonModel person = repository.findByDocument(document)
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found in database"));

            sendAudit(requestID, document, person);
            return ResponseEntity.ok(buildGetResponseWithRequestID(requestID, person));

        } catch (ResourceNotFoundException e) {
            return buildOperationCodeResponse(requestID, OperationCode.PERSON_NotFound);
        } catch (Exception e) {
            log.error("Internal error while retrieving person", e);
            return buildOperationCodeResponse(requestID, OperationCode.INTERNAL_ServerError);
        }
    }

    public ResponseEntity<Map<String, Object>> buildOperationCodeResponse(String requestID, OperationCode opCode) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("requestID", requestID);
        map.put("operationCode", opCode.getCode());
        map.put("returnDescription", opCode.getDescription());
        map.put("date", LocalDateTime.now());
        return ResponseEntity.status(opCode.getHttpStatus()).body(map);
    }

    private Map<String, Object> buildGetResponseWithRequestID(String requestID, PersonModel person) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("requestID", requestID);
        response.put("operationCode", OperationCode.SUCCESSFUL_Operation.getCode());
        response.put("returnDescription", OperationCode.SUCCESSFUL_Operation.getDescription());

        Map<String, Object> personMap = new LinkedHashMap<>();
        personMap.put("occupation", person.getOcupation());
        personMap.put("document", person.getDocument());
        personMap.put("name", person.getName());
        personMap.put("age", person.getAge());
        personMap.put("date", person.getDtLastUpdate());

        Map<String, Object> returnObject = new LinkedHashMap<>();
        returnObject.put("person", personMap);
        response.put("returnObject", returnObject);

        return response;
    }

    private void sendAudit(String requestID, Object requestOrDto, PersonModel person) {
        try {
            Object safeDto = requestOrDto != null ? requestOrDto : new Object();
            RabbitMQDTO auditMessage = new RabbitMQDTO("admin", requestID, safeDto, person, LocalDateTime.now());
            auditoryProducer.sendAuditory(auditMessage);
        } catch (Exception ex) {
            log.warn("RabbitMQ unavailable, audit not sent: {}", ex.getMessage());
        }
    }

    private boolean isInvalidRequest(String requestID) {
        return requestID == null || requestID.isBlank();
    }

    private boolean isInvalidDocument(String document) {
        return document == null || document.isBlank() || !document.matches("^[0-9]+$");
    }

    private String extractRequestID(PersonRequestDTO request) {
        return (request == null || request.requestID() == null || request.requestID().isBlank())
                ? null
                : request.requestID();
    }
}
