package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.service.PersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/person")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @PostMapping("/insert")
    public ResponseEntity<Map<String, Object>> insertPerson(@RequestBody PersonRequestDTO request) {
        return personService.addPerson(request);
    }

    @GetMapping("/get")
    public ResponseEntity<Map<String, Object>> getPerson(@RequestBody PersonRequestDTO request) {
        // Aqui usamos o requestID enviado no JSON
        String requestID = request.requestID();
        String document = request.person().document();
        return personService.getPerson(requestID, document);
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updatePerson(@RequestBody PersonRequestDTO request) {
        // Se o requestID mudar, o novo requestID será usado para auditoria e futuras operações
        return personService.updatePerson(request);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deletePerson(@RequestBody PersonRequestDTO request) {
        String requestID = request.requestID();
        String document = request.person().document();
        return personService.deletePerson(requestID, document);
    }
}
