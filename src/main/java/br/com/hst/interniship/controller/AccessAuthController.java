package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.dto.LoginResponseDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.AccessRepository;
import br.com.hst.interniship.service.AccessTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.hst.interniship.model.dto.AuthDTO;
import br.com.hst.interniship.model.dto.RegisterDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/access")
public class AccessAuthController {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private AccessRepository accessRepository;
    @Autowired
    private AccessTokenService accessTokenService;
    @Autowired
    AuditoryProducer auditoryProducer;

    private static final Logger log = LoggerFactory.getLogger(AccessAuthController.class);


    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid AuthDTO data){
        System.out.println("--------------------------- nome: " + data.login() + " --------------------------");
        try {
            String rawPassword = data.login() + data.password();
            var usernamePassword = new UsernamePasswordAuthenticationToken(data.login(), rawPassword);
            var auth = this.authenticationManager.authenticate(usernamePassword);
            var token = accessTokenService.generateToken((AccessModel) auth.getPrincipal());

            log.warn("Requisição de Login feita com sucesso");
            return ResponseEntity.ok(new LoginResponseDTO(token));
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("Erro", "Login em Access - Login inválido"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity register(@RequestBody @Valid RegisterDTO data) {

        if (accessRepository.findByLogin(data.login()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Login já cadastrado");
        }

        String rawPassword = new StringBuilder(data.login()).append(data.password()).toString();
        String encryptedPassword = new BCryptPasswordEncoder().encode(rawPassword);
        AccessModel newAccessModel = AccessModel.builder()
                .login(data.login())
                .password(encryptedPassword)
                .build();

        accessRepository.save(newAccessModel);

        log.warn("-------------------ACCESSMODEL: {}", newAccessModel.toString());
        log.warn("Cadastro realizado com sucesso!");
        return ResponseEntity.ok(newAccessModel);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleJsonParseError(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Erro no formato JSON. Verifique se todos os campos obrigatórios estão presentes: name, document, ocupation, age. " +
                        "Exemplo: {\"login\":\"usuario@email.com\",\"password\":\"hU37FKc802F\"");
    }

}
