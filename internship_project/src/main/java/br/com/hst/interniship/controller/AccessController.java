package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.Study_HoursModel;
import br.com.hst.interniship.model.dto.AuthDTO;
import br.com.hst.interniship.model.dto.RegisterDTO;
import br.com.hst.interniship.service.AccessService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.service.PersonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/auth")
public class AccessController {

    @Autowired
    AccessService accessService;

    private static final Logger log = LoggerFactory.getLogger(AccessController.class);

    @GetMapping("/get")
    public ResponseEntity<?> get() {
        log.info("Recebida requisição para GET ALL in ACCESS CONTROLLER");
        try {
            List<AccessModel> get = accessService.findAll();
            log.debug("Requisição GET de todos os ACESSOS");
            return ResponseEntity.ok(get);

        } catch (Exception exception) {
            log.error("Erro ao fazer o levantamento de ACESSOS", exception);
            return ResponseEntity.status(500).body("Erro interno no GET in ACCESS CONTROLLER");
        }
    }

    @GetMapping("/get/{idAccess}")
    public ResponseEntity<?> getByIdAccess(@PathVariable Long idAccess) {
        log.info("Recebida requisição para GET BY ID in ACCESS CONTROLLER");

        try {
            Optional<AccessModel> getById = accessService.findById(idAccess);
            log.debug("Requisição de GET BY ID");
            return ResponseEntity.ok(getById);
        } catch (ResponseStatusException responseStatusException) {
            log.warn("Conta ACCESS com id {} não encontrado", idAccess);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("ERRO", responseStatusException.getMessage()));
        } catch (Exception exception) {
            log.error("Erro ao fazer o GET BY ID in ACCESS CONTROLLER", exception);
            return ResponseEntity.status(500).body("Erro interno ao efetuar o GET BY LOGIN");
        }
    }
}
