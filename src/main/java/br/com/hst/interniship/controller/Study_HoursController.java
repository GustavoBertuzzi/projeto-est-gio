package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.dto.StudyHoursDTO;
import br.com.hst.interniship.model.dto.StudyHoursDeleteDTO;
import br.com.hst.interniship.service.Study_HoursService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/study")
public class Study_HoursController {

    private final Study_HoursService study_HoursService;

    public Study_HoursController(Study_HoursService study_HoursService){
        this.study_HoursService = study_HoursService;
    }

    @PostMapping("/launch")
    @Operation(summary = "Lança horas de estudo", description = "Adiciona horas de estudo para um material já existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Horas de estudo registradas com sucesso"),
            @ApiResponse(responseCode = "400", description = "Inserção de dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    })
    public ResponseEntity<?> launch(@RequestBody @Valid StudyHoursDTO studyHoursDTO) {
        var response = study_HoursService.addHours(studyHoursDTO);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "Exclui horas de estudo", description = "Exclui (subtrai) horas de estudo de um material. Pode apagar todas as horas ou apenas parcialmente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Horas excluídas com sucesso."),
            @ApiResponse(responseCode = "400", description = "Parâmetro ou requisição inválida."),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido."),
            @ApiResponse(responseCode = "403", description = "O usuário não possui a permissão para excluir horas de estudo."),
            @ApiResponse(responseCode = "404", description = "Material não encontrado."),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a exclusão das horas.")
    })
    public ResponseEntity<?> delete(@RequestBody @Valid StudyHoursDeleteDTO studyHoursDeleteDTO) {
        var response = study_HoursService.delete(studyHoursDeleteDTO);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @GetMapping("/get")
    @Operation(summary = "Requisição de Horas estudadas", description = "Lista as horas lançadas para todos os materiais.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Parâmetros inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Permissão negada"),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a consulta")
    })
    public ResponseEntity<?> get() {
        var result = study_HoursService.findAll();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/get/{document}")
    @Operation(summary = "Requisição de Materiais", description = "Lista os materiais e horas lançadas com base em um documento.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso"),
            @ApiResponse(responseCode = "204", description = "Nada encontrado para o documento fornecido"),
            @ApiResponse(responseCode = "400", description = "Parâmetros inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido"),
            @ApiResponse(responseCode = "403", description = "Permissão negada"),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a consulta")
    })
    public ResponseEntity<?> getById(
            @Parameter(name = "document", description = "Documento da pessoa", example = "12345678900")
            @PathVariable String document){
        var response = study_HoursService.findByDocument(document);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }
}
