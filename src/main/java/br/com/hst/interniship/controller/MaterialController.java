package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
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
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import br.com.hst.interniship.service.MaterialService;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Objects;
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
            BaseResponse savedMaterialDTO = materialService.insertMaterial(materialRequestDTO);
            savedMaterialDTO.setRequestID(materialRequestDTO.requestID());

            return ResponseEntity.status(savedMaterialDTO.getHttpStatus()).body(savedMaterialDTO);

        } catch (ResponseStatusException responseStatusException) {
            BaseResponse erro = new BaseResponse(
                    materialRequestDTO.requestID(),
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
    public ResponseEntity<BaseResponse> getMaterialByDocumentAndMaterialCode(@RequestBody @Valid MaterialGetRequestDTO getDTO) {
        log.info("Requisição GET de Materiais");

        boolean hasMaterialCode = false;

        if (getDTO.materialCode() != null) {
            if (getDTO.materialCode().materialCode() != null && !getDTO.materialCode().materialCode().isBlank()) {
                hasMaterialCode = true;
            }
        }


        List<MaterialModel> materials;

        try {

            if (hasMaterialCode) {
                log.warn("ENTREI EM HAS DOCUMENT E MATERIAL CODE");
                materials = materialService.findByDocumentAndMaterialCode(getDTO);
            } else {
                log.warn("ENTREI EM HAS DOCUMENT E NÃO MATERIAL CODE");
                materials = materialService.findByDocument(getDTO.person().document());
            }

            if (materials.isEmpty()) {
                return ResponseEntity.ok(new BaseResponse(
                        getDTO.requestID(),
                        OperationCode.MATERIAL_NotFound.getCode(),
                        OperationCode.MATERIAL_NotFound.getDescription(),
                        materials,
                        OperationCode.MATERIAL_NotFound.getHttpStatus()
                ));
            }

            return ResponseEntity.ok(new BaseResponse(
                    getDTO.requestID(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription(),
                    materials,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            ));

        } catch (ResponseStatusException responseStatusException) {
            log.warn("Catch -> ResponseStatusException em Material Controller / Get");
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(new BaseResponse(
                    getDTO.requestID(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    responseStatusException.getReason(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()));

        } catch (Exception exception) {
            log.error("Catch -> Exception em Material Controller / Get: ", exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponse(
                    getDTO.requestID(),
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
            BaseResponse response = materialService.updateMaterial(materialDTO.person().document(), materialDTO);
            return ResponseEntity.status(response.getHttpStatus()).body(response);

        } catch (ResponseStatusException responseStatusException) {
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(new BaseResponse(
                    materialDTO.requestID(),
                    responseStatusException.getStatusCode().toString(),
                    responseStatusException.getReason() + ": Erro ao processar MATERIAL UPDATE",
                    null,
                    HttpStatus.valueOf(responseStatusException.getStatusCode().value())
            ));
        } catch (Exception exception) {
            log.error("Erro inesperado ao atualizar material: {}", exception.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponse(
                    materialDTO.requestID(),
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
                    deleteDTO.requestID(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription() + ": Erro ao processar MATERIAL DELETE",
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(erro);

        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handlerException(MethodArgumentNotValidException ex) {
        String idRequest = null;

        Object target = ex.getBindingResult().getTarget();
        if (target instanceof MaterialGetRequestDTO dto) {
            idRequest = dto.requestID();
        } else if (target instanceof MaterialDeleteDTO dto) {
            idRequest = dto.requestID();
        } else if (target instanceof MaterialRequestDTO dto) {
            idRequest = dto.requestID();
        }

        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();

        boolean size = fieldErrors.stream()
                .anyMatch(error -> "Size".equalsIgnoreCase(error.getCode()));

        boolean notblank = fieldErrors.stream()
                .anyMatch(error -> "NotBlank".equalsIgnoreCase(error.getCode())
                        || "NotNull".equalsIgnoreCase(error.getCode()));

        boolean pattern = fieldErrors.stream()
                .anyMatch(error -> "Pattern".equalsIgnoreCase(error.getCode()));

        OperationCode operationCode;
        if (notblank) {
            operationCode = OperationCode.ARGUMENT_NullOrEmpty;
        } else if (size) {
            operationCode = OperationCode.VARIABLE_MAX_CHARACTER;
        } else if (pattern) {
            operationCode = OperationCode.INVALID_RequestValue;
        } else {
            operationCode = OperationCode.INVALID_RequestValue;
        }

        String errorMessage = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; " + System.lineSeparator()));

        if (errorMessage.isBlank()) {
            errorMessage = "Erro de validação no modelo";
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse(
                        idRequest,
                        operationCode.getCode(),
                        errorMessage,
                        null,
                        operationCode.getHttpStatus()
                ));
    }




}
