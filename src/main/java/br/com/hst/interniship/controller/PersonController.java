package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonGetRequestDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonDeleteDTO;
import br.com.hst.interniship.service.BaseResponse;
import br.com.hst.interniship.service.PersonService;
import jakarta.validation.Valid;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/person")
@Validated
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @PostMapping("/insert")
    public ResponseEntity<Map<String, Object>> insertPerson(@Valid @RequestBody PersonRequestDTO request) {
        if (isInvalidRequest(request.requestID())) {
            return buildBadRequestResponse("RequestID is required");
        }
        return personService.addPerson(request);
    }

    @GetMapping("/get")
    public ResponseEntity<Map<String, Object>> getPerson(@Valid @RequestBody PersonGetRequestDTO request) {
        if (isInvalidRequest(request.requestID())) {
            return buildBadRequestResponse("RequestID is required");
        }

        return personService.getPerson(request.requestID(), request.person().document());
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updatePerson(@Valid @RequestBody PersonRequestDTO request) {
        if (isInvalidRequest(request.requestID())) {
            return buildBadRequestResponse("RequestID is required");
        }
        return personService.updatePerson(request);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deletePerson(@Valid @RequestBody PersonDeleteDTO request) {
        if (isInvalidRequest(request.requestID())) {
            return buildBadRequestResponse("RequestID is required");
        }

        return personService.deletePerson(request.requestID(), request.person().document());
    }

    private boolean isInvalidRequest(String requestID) {
        return requestID == null || requestID.isBlank();
    }

    private ResponseEntity<Map<String, Object>> buildBadRequestResponse(String message) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("returnDescription", message);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    private String extractRequestID(Object target) {
        if (target instanceof PersonRequestDTO dto && dto.requestID() != null && !dto.requestID().isBlank()) {
            return dto.requestID();
        }
        return null;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleValidationException(MethodArgumentNotValidException ex) {
        String requestID = extractRequestID(ex.getBindingResult().getTarget());

        List<String> allErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.toList());

        String errorMessage = allErrors.isEmpty() ? "Validation error" : String.join("; ", allErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse(
                        requestID,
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
                        "Internal server error",
                        null,
                        HttpStatus.INTERNAL_SERVER_ERROR
                ));
    }
}
