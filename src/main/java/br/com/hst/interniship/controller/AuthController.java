package br.com.hst.interniship.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.AuthDTO;
import br.com.hst.interniship.model.dto.LoginDTO;
import br.com.hst.interniship.model.dto.RegisterDTO;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.service.TokenService;
import jakarta.validation.Valid;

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

        return ResponseEntity.ok(new LoginDTO(token));
    }

    @PostMapping("/register")
    public ResponseEntity register(@RequestBody @Valid RegisterDTO data){

        if(this.personRepository.findByDocument(data.document()) != null) {
            return ResponseEntity.badRequest().build();
        }

        //String encryptedPassword = new BCryptPasswordEncoder().encode(data.password());
        PersonModel newPersonModel = new PersonModel(null, data.name(), data.document(), data.age(), data.ocupation(), null);

        this.personRepository.save(newPersonModel);
        return ResponseEntity.ok().build();
    }
}
