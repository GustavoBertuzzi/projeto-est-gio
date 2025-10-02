package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.dto.RegisterDTO;
import br.com.hst.interniship.model.dto.materialDTO.*;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.security.SecurityConfig;
import br.com.hst.interniship.service.AccessTokenService;
import br.com.hst.interniship.service.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import br.com.hst.interniship.service.MaterialService;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/material")
@Tag(name = "material", description = "CRUD de Materiais")
@SecurityRequirement(name = SecurityConfig.SECURITY)
public class MaterialController {

    private static final Logger log = LoggerFactory.getLogger(MaterialController.class);

    @Autowired
    PersonRepository personRepository;
    @Autowired
    MaterialService materialService;
    @Autowired
    AuditoryProducer auditoryProducer;
    @Autowired
    AccessTokenService accessTokenService;

    //Salvar Material estudado (/material/insert)
    @PostMapping("/insert")
    @Operation(summary = "Insere um novo material", description = "Adiciona um novo material para uma pessoa")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Material criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Inserção de dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autorizado. O token não foi fornecido ou é inválido."),
            @ApiResponse(responseCode = "403", description = "Acesso negado. O usuário não tem permissão para realizar esta operação."),
            @ApiResponse(responseCode = "409", description = "Conflito. O Material inserido já existe no sistema"),
            @ApiResponse(responseCode = "500", description = "Erro interno no servidor")
    })
    public ResponseEntity<BaseResponse> insertMaterial(@RequestBody @Valid MaterialRequestDTO materialRequestDTO) {
        log.info("Requisição de Inserção de Material");

        try {
            BaseResponse savedMaterialDTO = materialService.save(materialRequestDTO);
            savedMaterialDTO.setRequestId(materialRequestDTO.requestId());

            return ResponseEntity.status(savedMaterialDTO.getHttpStatus()).body(savedMaterialDTO);

        } catch (ResponseStatusException responseStatusException) {
            BaseResponse erro = new BaseResponse(
                    materialRequestDTO.requestId(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription() + ": Erro ao processar MATERIAL INSERT",
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(erro);

        }
    }

    //Trazer Material estudado (/material/get)
    @GetMapping("/get")
    @Operation(summary = "Requisição de Materiais", description = "Lista os materiais com base em dados inseridos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso"),
            @ApiResponse(responseCode = "204", description = "Nenhum material foi encontrado com os parâmetros fornecidos."),
            @ApiResponse(responseCode = "400", description = "Parâmetros inválidos no corpo da requisição."),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido."),
            @ApiResponse(responseCode = "403", description = "O usuário não possui permissão para realizar consultas."),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a consulta.")
    })
    public ResponseEntity<BaseResponse> getMaterialByDocumentAndMaterialCode(@RequestBody @Valid MaterialRequestDTO getDTO) {
        log.info("Requisição GET de Materiais");
        boolean hasDocument = false;
        boolean hasMaterialCode = false;

        if (getDTO.person() != null) {
            if (getDTO.person().document() != null && !getDTO.person().document().isBlank()) {
                hasDocument = true;
            }
        }

        if (getDTO.material() != null) {
            if (getDTO.material().materialCode() != null && !getDTO.material().materialCode().isBlank()) {
                hasMaterialCode = true;
            }
        }

        try {
            List<MaterialModel> materials;

            if (!(hasDocument) && !(hasMaterialCode)) {
                // nenhum dos dois informado
                materials = materialService.findAll();

            } else if ((hasDocument) && !(hasMaterialCode)){
                // só documento
                materials = materialService.findByDocument(getDTO.person().document());

            } else if (hasDocument) {
                // documento + materialCode
                materials = materialService.findByDocumentAndMaterialCode(
                        getDTO.person().document(),
                        getDTO.material().materialCode());

            } else {
                // caiu aqui = materialCode informado mas sem document
                return ResponseEntity.badRequest().body(new BaseResponse(
                        getDTO.requestId(),
                        OperationCode.INVALID_RequestValue.getCode(),
                        "Não é permitido informar materialCode sem informar document",
                        getDTO,
                        OperationCode.INVALID_RequestValue.getHttpStatus()
                ));
            }


            if (materials.isEmpty()) {
                return ResponseEntity.ok(new BaseResponse(
                        getDTO.requestId(),
                        OperationCode.MATERIAL_NotFound.getCode(),
                        OperationCode.MATERIAL_NotFound.getDescription(),
                        materials,
                        OperationCode.MATERIAL_NotFound.getHttpStatus()
                ));
            }

            return ResponseEntity.ok(new BaseResponse(
                    getDTO.requestId(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription(),
                    materials,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            ));

        } catch (ResponseStatusException responseStatusException) {
            log.warn("Catch -> ResponseStatusException em Material Controller / Get");
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(new BaseResponse(
                    getDTO.requestId(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    responseStatusException.getReason(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()));

        } catch (Exception exception) {
            log.error("Catch -> Exception em Material Controller / Get: ", exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponse(
                    getDTO.requestId(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            ));
        }
    }




    //Atualizar Material estudado (/material/update)
    @PutMapping("/update")
    @Operation(summary = "Atualiza material existente", description = "Atualiza os dados de um material já cadastrado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Material atualizado com sucesso."),
            @ApiResponse(responseCode = "400", description = "Dados inválidos no corpo da requisição."),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido."),
            @ApiResponse(responseCode = "403", description = "O usuário não possui permissão para atualizar o material."),
            @ApiResponse(responseCode = "404", description = "Material não encontrado para o código informado."),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a atualização.")
    })
    public ResponseEntity<BaseResponse> updateMaterialByMaterialCode(@RequestBody @Valid MaterialRequestDTO materialDTO) {
        log.info("Requisição UPDATE de Material para documento {}", materialDTO.person().document());
        try {
            BaseResponse response = materialService.update(materialDTO.person().document(), materialDTO);
            return ResponseEntity.status(response.getHttpStatus()).body(response);

        } catch (ResponseStatusException responseStatusException) {
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(new BaseResponse(
                    materialDTO.requestId(),
                    responseStatusException.getStatusCode().toString(),
                    responseStatusException.getReason() + ": Erro ao processar MATERIAL UPDATE",
                    null,
                    HttpStatus.valueOf(responseStatusException.getStatusCode().value())
            ));
        } catch (Exception exception) {
            log.error("Erro inesperado ao atualizar material: {}", exception.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponse(
                    materialDTO.requestId(),
                    OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                    OperationCode.ARGUMENT_NullOrEmpty.getDescription(),
                    null,
                    OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
            ));
        }
    }


    @DeleteMapping("/delete")
    @Operation(summary = "Deleta um material existente", description = "Exclui material pelas informações inseridas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Material excluído com sucesso."),
            @ApiResponse(responseCode = "400", description = "Parâmetro ou requisição inválida."),
            @ApiResponse(responseCode = "401", description = "Token de autenticação ausente ou inválido."),
            @ApiResponse(responseCode = "403", description = "O usuário não possui a permissão para excluir o Material."),
            @ApiResponse(responseCode = "404", description = "Material não encontrado pelo código informado."),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar a exclusão do Material.")
    })
    public ResponseEntity<BaseResponse> deleteMaterialByDocumentAndMaterialCode(@RequestBody @Valid MaterialDeleteDTO deleteDTO) {
        log.info("Requisição DELETE de Material para o documento {}", deleteDTO.person().document());

        try {
            BaseResponse response = materialService.deleteMaterial(deleteDTO);
            return ResponseEntity.status(response.getHttpStatus()).body(response);

        } catch (ResponseStatusException responseStatusException) {
            BaseResponse erro = new BaseResponse(
                    deleteDTO.requestId(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription() + ": Erro ao processar MATERIAL DELETE",
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(erro);

        } catch (Exception exception) {
            log.error("Erro inesperado ao deletar material: {}", exception.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponse(
                    deleteDTO.requestId(),
                    OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                    OperationCode.ARGUMENT_NullOrEmpty.getDescription(),
                    null,
                    OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
            ));
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handlerException(MethodArgumentNotValidException ex) {
        String idRequest = null;
        if (ex.getBindingResult().getTarget() instanceof MaterialRequestDTO materialRequestDTO) {
            idRequest = materialRequestDTO.requestId();
        }

        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        if (errorMessage.isEmpty()) {
            errorMessage ="Erro de validação no modelo";
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse(
                        idRequest,
                        OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                        errorMessage,
                        null,
                        OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
                ));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<BaseResponse> handleConstraintViolation(ConstraintViolationException ex) {

        String errorMessage = ex.getConstraintViolations()
                .stream()
                .map(cv -> cv.getMessage())
                .collect(Collectors.joining("; "));

        if (errorMessage.isEmpty()) {
            errorMessage ="Erro de validação no modelo";
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse(
                        null, // aqui pode ser requestId se você conseguir recuperar do contexto
                        OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                        errorMessage,
                        null,
                        OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
                ));
    }


}
