package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.dto.LoginResponseDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.AccessRepository;
import br.com.hst.interniship.service.AccessTokenService;
import br.com.hst.interniship.service.BaseResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
    public BaseResponse login(@RequestBody @Valid AuthDTO data){
        System.out.println("--------------------------- nome: " + data.login() + " --------------------------");
        try {
            String rawPassword = data.login() + data.password();
            var usernamePassword = new UsernamePasswordAuthenticationToken(data.login(), rawPassword);
            var auth = this.authenticationManager.authenticate(usernamePassword);
            var token = accessTokenService.generateToken((AccessModel) auth.getPrincipal());

            RabbitMQDTO dataDTO = new RabbitMQDTO(
                    data.login(),
                    data.requestID(),
                    Map.of("login", data.login()),
                    Map.of("status", "Sucesso na requisição de Login"),
                    LocalDateTime.now()
            );

            try {
                auditoryProducer.sendAuditory(dataDTO);
                log.warn("Enviando mensagem com sucesso de Login para RabbitMQ (Access)");
            } catch (Exception exception) {
                log.warn("Falha ao enviar mensagem de Login para RabbitMQ (Access): {}", exception.getMessage());
            }

            return new BaseResponse(
                    data.requestID(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription(),
                    token,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );

        } catch (UsernameNotFoundException e) {
            return new BaseResponse(
                    data.requestID(),
                    OperationCode.LOGIN_NotFound.getCode(),
                    OperationCode.LOGIN_NotFound.getDescription(),
                    null,
                    OperationCode.LOGIN_NotFound.getHttpStatus()
            );
        } catch (BadCredentialsException e) {
            return new BaseResponse(
                    data.requestID(),
                    OperationCode.INVALID_Credentials.getCode(),
                    OperationCode.INVALID_Credentials.getDescription(),
                    null,
                    OperationCode.INVALID_Credentials.getHttpStatus()
            );
        } catch (Exception e) {
            return new BaseResponse(
                    data.requestID(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
        }
    }

    @PostMapping("/register")
    public BaseResponse register(@RequestBody @Valid RegisterDTO data) {

        if (accessRepository.findByLogin(data.login()).isPresent()) {
            return new BaseResponse(
                    data.requestID(),
                    OperationCode.LOGIN_AlreadyExists.getCode(),
                    OperationCode.LOGIN_AlreadyExists.getDescription(),
                    data,
                    OperationCode.LOGIN_AlreadyExists.getHttpStatus()
            );
        }

        String rawPassword = new StringBuilder(data.login()).append(data.password()).toString();
        String encryptedPassword = new BCryptPasswordEncoder().encode(rawPassword);

        AccessModel newAccessModel = AccessModel.builder()
                .login(data.login())
                .password(encryptedPassword)
                .requestID(data.requestID())
                .build();

        accessRepository.save(newAccessModel);

        RabbitMQDTO registerDTO = new RabbitMQDTO(
                newAccessModel.getLogin(),
                data.requestID(),
                Map.of("register", newAccessModel.getLogin()),
                Map.of("status", "Sucesso na requisição de Registro"),
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(registerDTO);
            log.warn("Enviando mensagem com sucesso de Registro para RabbitMQ (Access)");
        } catch (Exception exception) {
            log.warn("Falha ao enviar mensagem de Registro para RabbitMQ (Access): {}", exception.getMessage());
        }


        log.warn("Cadastro efetuado para o usuário {}", newAccessModel.toString());
        log.warn("Cadastro realizado com sucesso!");

        return new BaseResponse(
                data.requestID(),
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                null,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleJsonParseError(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Erro no formato JSON. Verifique se todos os campos obrigatórios estão presentes: name, document, ocupation, age. " +
                        "Exemplo: {\"login\":\"usuario@email.com\",\"password\":\"hU37FKc802F\"");
    }

}
