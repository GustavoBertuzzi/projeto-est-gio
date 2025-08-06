package br.com.hst.interniship.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.RegisterDTO;
import br.com.hst.interniship.service.MaterialService;
import br.com.hst.interniship.service.PersonService;

import java.util.Optional;

@RestController
@RequestMapping("/person")
@AllArgsConstructor
@NoArgsConstructor
public class PersonController {
    @Autowired
    PersonService personService;
    @Autowired
    MaterialService materialService;

    //Adicionar Pessoa(/person/insert)
    @PostMapping("/insert")
    public ResponseEntity<PersonModel> insert(@RequestBody @Valid PersonModel personModel) {
        return ResponseEntity.ok(personService.save(personModel));
    }

    // Pessoa(/person/update)
    @PutMapping("/update/{id}")
    public ResponseEntity<PersonModel> update(@PathVariable Long id, @RequestBody @Valid PersonModel personModel) {
        return ResponseEntity.ok(personService.update(id, personModel));
    }

    //Trazer Pessoa Cadastrada (/person/get)
    //TESTAR ESTE GET
    @GetMapping("/get/{document}")
    public ResponseEntity<PersonModel> get(@PathVariable String document) {
        Optional<PersonModel> optionalPerson = personService.get(document);

        if (optionalPerson.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(optionalPerson.get());
    }

}
