package controller;

import jakarta.validation.Valid;
import model.PersonModel;
import model.dto.RegisterDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import service.PersonService;

@RestController
@RequestMapping("/person")
public class PersonController {
    //Adicionar Pessoa(/person/insert)

    // Pessoa(/person/update)

    //Trazer Pessoa Cadastrada (/person/get)

    //Remover material de uma pessoa (/material/delete) --> Este EndPoint deve ser implementado no MaterialController!
}
