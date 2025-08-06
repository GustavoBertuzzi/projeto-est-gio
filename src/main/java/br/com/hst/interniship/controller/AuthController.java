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
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.name(), data.document());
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

        String encryptedPassword = new BCryptPasswordEncoder().encode(data.document());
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

}
