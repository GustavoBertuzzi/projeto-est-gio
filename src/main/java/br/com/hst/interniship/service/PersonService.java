package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.exception.ResourceNotFoundException;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonUpdateDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.MaterialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PersonService {

    private static final Logger log = LoggerFactory.getLogger(PersonService.class);
    private final PersonRepository repository;
    private final MaterialRepository materialRepository;
    private final AuditoryProducer auditoryProducer;
    private final Validator validator;

    public PersonService(PersonRepository repository, MaterialRepository materialRepository, AuditoryProducer auditoryProducer) {
        this.repository = repository;
        this.materialRepository = materialRepository;
        this.auditoryProducer = auditoryProducer;

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    public ResponseEntity<Map<String, Object>> addPerson(PersonRequestDTO request) {
        if (request == null || request.requestID() == null || request.requestID().isBlank()) {
            return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);
        }

        String requestID = request.requestID();
        PersonDTO dto = request.person();

        if (dto.document() == null || dto.document().isBlank()) {
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);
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
        if (request == null || request.requestID() == null || request.requestID().isBlank()) {
            return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);
        }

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
        if (requestID == null || requestID.isBlank()) {
            return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);
        }

        if (document == null || document.isBlank()) {
            return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }

        if (!document.matches("^[0-9]+$")) {
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);
        }

        try {
            PersonModel person = repository.findByDocument(document)
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found at database"));

            // Verificar se a pessoa tem material registrado
            if (!materialRepository.findByPersonDocument(document).isEmpty()) {
                return buildOperationCodeResponse(requestID, OperationCode.PERSON_HAS_MATERIAL);
            }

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
        if (requestID == null || requestID.isBlank()) {
            return buildOperationCodeResponse(null, OperationCode.ARGUMENT_NullOrEmpty);
        }

        if (document == null || document.isBlank()) {
            return buildOperationCodeResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }

        if (!document.matches("^[0-9]+$")) {
            return buildOperationCodeResponse(requestID, OperationCode.INVALID_RequestValue);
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
        map.put("requestID", requestID != null ? requestID : null);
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

        Map<String, Object> returnObject = new LinkedHashMap<>();
        Map<String, Object> personMap = new LinkedHashMap<>();
        personMap.put("ocupation", person.getOcupation());
        personMap.put("document", person.getDocument());
        personMap.put("name", person.getName());
        personMap.put("age", person.getAge());
        personMap.put("date", person.getDt_last_update());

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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handlerException(MethodArgumentNotValidException ex) {
        String idRequest = null;
        if (ex.getBindingResult().getTarget() instanceof PersonRequestDTO registerDTO) {
            idRequest = registerDTO.requestID();
        }

        if (idRequest == null || idRequest.isBlank()) {
            idRequest = null;
        }

        List<String> allErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.toList());

        String errorMessage = allErrors.isEmpty() ? "Erro de validação" : String.join("; ", allErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse(
                        idRequest,
                        OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                        errorMessage,
                        null,
                        OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new BaseResponse(
                        null,
                        OperationCode.INTERNAL_ServerError.getCode(),
                        "Erro interno do servidor",
                        null,
                        HttpStatus.INTERNAL_SERVER_ERROR
                ));
    }

    public ResponseEntity<Map<String, Object>> updatePerson(Long personId, PersonUpdateDTO updateRequest) {
        return null;
    }
}
