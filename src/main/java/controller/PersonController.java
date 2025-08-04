package controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import service.PersonService;

@RestController
@RequestMapping("/person")
public class PersonController {
    private PersonService personService;

    public PersonController (PersonService personService){
        this.personService = personService;
    }
    //@PostMapping("/insert")
    //public ResponseEntity insert
}
