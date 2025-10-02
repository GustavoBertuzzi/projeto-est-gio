package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.exception.ResourceNotFoundException;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.*;
import br.com.hst.interniship.service.AccessTokenService;
import br.com.hst.interniship.service.BaseResponse;
import br.com.hst.interniship.service.PersonService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/person")
public class PersonController {

    private static final Logger logger = LoggerFactory.getLogger(PersonController.class);
    private final PersonService personService;

    @Autowired
    AccessTokenService accessTokenService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @PostMapping("/insert")
    public ResponseEntity<BaseResponse> insertPerson(@RequestBody @Valid PersonRequestDTO request) {
        String requestID = request.requestID();
        logger.info("[RequestID: {}] Inserindo pessoa: {}", requestID, request.person());

        try {
            personService.addPerson(request);
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription(),
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.PERSON_AlreadyExists.getCode(),
                    OperationCode.PERSON_AlreadyExists.getDescription(),
                    null,
                    OperationCode.PERSON_AlreadyExists.getHttpStatus()
            );
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(500).body(response);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<BaseResponse> updatePersonDate(@RequestBody @Valid PersonUpdateDTO request) {
        String requestID = request.requestId();
        PersonDTO person = request.person();
        logger.info("[RequestID: {}] Atualizando pessoa: {}", requestID, request);

        try {
            personService.updatePerson(new PersonRequestDTO(
                    requestID,
                    new PersonDTO(
                            person.name(),
                            person.document(),
                            person.age(),
                            person.ocupation()
                    )
            ));

            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription(),
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );

            return ResponseEntity.status(response.getHttpStatus()).body(response);

        } catch (ResourceNotFoundException e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.PERSON_NotFound.getCode(),
                    e.getMessage(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
            return ResponseEntity.status(response.getHttpStatus()).body(response);

        } catch (Exception e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(response.getHttpStatus()).body(response);
        }
    }


    @GetMapping("/get")
    public ResponseEntity<BaseResponse> getPersonByDocument(@RequestBody @Valid PersonGetDTO request) {
        String requestID = "req-" + System.currentTimeMillis();
        logger.info("[RequestID: {}] Buscando pessoa com documento: {}", requestID, request.person().document());
        try {
            PersonModel person = personService.getPerson(request.person().document());
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription(),
                    person,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.PERSON_NotFound.getCode(),
                    e.getMessage(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
            return ResponseEntity.status(404).body(response);
        } catch (Exception e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<BaseResponse> deletePerson(@RequestBody @Valid PersonDeleteDTO request) {
        String requestID = "req-" + System.currentTimeMillis();
        logger.info("[RequestID: {}] Deletando pessoa com documento: {}", requestID, request.person().document());
        try {
            personService.deletePerson(request.person().document());

            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription(),
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.MATERIAL_StillRelated.getCode(),
                    e.getMessage(),
                    null,
                    OperationCode.MATERIAL_StillRelated.getHttpStatus()
            );
            return ResponseEntity.badRequest().body(response);
        } catch (ResourceNotFoundException e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.PERSON_NotFound.getCode(),
                    e.getMessage(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
            return ResponseEntity.status(404).body(response);
        } catch (Exception e) {
            BaseResponse response = new BaseResponse(
                    requestID,
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(500).body(response);
        }
    }
}
