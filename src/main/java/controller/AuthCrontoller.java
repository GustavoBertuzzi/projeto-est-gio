package controller;


import model.PersonModel;
import model.dto.AuthDTO;
import model.dto.LoginDTO;
import model.dto.RegisterDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import repository.PersonRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")

public class AuthCrontoller {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private PersonRepository personRepository;
    //@Autowired
    //private TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid AuthDTO data){
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.name(), data.document());
        var auth = this.authenticationManager.authenticate(usernamePassword);
        //var token = tokenService.generateToken((UsuarioModel) auth.getPrincipal());

        return ResponseEntity.ok(new LoginDTO(token));
    }
    @PostMapping("/register")
    public ResponseEntity register(@RequestBody @Valid RegisterDTO data){
        if(this.personRepository.findByName(data.name()) != null) return ResponseEntity.badRequest().build();

        //String encryptedPassword = new BCryptPasswordEncoder().encode(data.password());
        PersonModel newPersonModel = new PersonModel(null, data.name(), data.document(), data.age(), data.ocupation(), data.dt_last_update());

        this.personRepository.save(newPersonModel);

        return ResponseEntity.ok().build();
    }
}
