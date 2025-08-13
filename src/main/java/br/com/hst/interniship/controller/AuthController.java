package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.dto.LoginResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.AuthDTO;
import br.com.hst.interniship.model.dto.RegisterDTO;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private TokenService tokenService;


    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid AuthDTO data){
        System.out.println("--------------------------- nome: " + data.name() + " --------------------------");
        // autentica usando documento como username e senha (senha foi salva como hash do documento no registro)
        String rawPassword = data.name() + data.document();
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.document(), rawPassword);
        var auth = this.authenticationManager.authenticate(usernamePassword);
        var token = tokenService.generateToken((PersonModel) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @PostMapping("/register")
    public ResponseEntity register(@RequestBody @Valid RegisterDTO data) {

        if (personRepository.findByDocument(data.document()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Documento já cadastrado");
        }

        if (personRepository.findByName(data.name()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Nome já cadastrado");
        }
        String rawPassword = new StringBuilder(data.name()).append(data.document()).toString();
        String encryptedPassword = new BCryptPasswordEncoder().encode(rawPassword);
        PersonModel newPersonModel = PersonModel.builder()
                .name(data.name())
                .document(data.document())
                .age(data.age())
                .ocupation(data.ocupation())
                .password(encryptedPassword)
                .dt_last_update(LocalDateTime.now())
                .build();

        personRepository.save(newPersonModel);
        return ResponseEntity.ok(newPersonModel);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleJsonParseError(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Erro no formato JSON. Verifique se todos os campos obrigatórios estão presentes: name, document, ocupation, age. " +
                      "Exemplo: {\"name\":\"João\",\"document\":\"12345678900\",\"ocupation\":\"Desenvolvedor\",\"age\":25}");
    }

}
