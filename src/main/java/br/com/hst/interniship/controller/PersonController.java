package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonGetRequestDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonDeleteDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonDeleteDocumentDTO;
import br.com.hst.interniship.service.PersonService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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
        if (request == null || request.requestID() == null || request.requestID().isBlank()) {
            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("operationCode", "33");
            errorResponse.put("returnDescription", "RequestID é obrigatório");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        return personService.addPerson(request);
    }

    @GetMapping("/get")
    public ResponseEntity<Map<String, Object>> getPerson(@Valid @RequestBody PersonGetRequestDTO request) {
        if (request == null || request.requestID() == null || request.requestID().isBlank()) {
            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("operationCode", "33");
            errorResponse.put("returnDescription", "RequestID é obrigatório");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        String requestID = request.requestID();
        String document = request.person().document();
        return personService.getPerson(requestID, document);
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updatePerson(@Valid @RequestBody PersonRequestDTO request) {
        if (request == null || request.requestID() == null || request.requestID().isBlank()) {
            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("operationCode", "33");
            errorResponse.put("returnDescription", "RequestID é obrigatório");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        return personService.updatePerson(request);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deletePerson(@Valid @RequestBody PersonDeleteDTO request) {
        if (request == null || request.requestID() == null || request.requestID().isBlank()) {
            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("operationCode", "33");
            errorResponse.put("returnDescription", "RequestID é obrigatório");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        String requestID = request.requestID();
        String document = request.person().document();
        return personService.deletePerson(requestID, document);
    }
}
