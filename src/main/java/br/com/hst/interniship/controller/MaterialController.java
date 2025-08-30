package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialGetResponse;
import br.com.hst.interniship.model.dto.materialDTO.MaterialRequestDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.security.SecurityConfig;
import br.com.hst.interniship.service.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.Access;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import br.com.hst.interniship.service.MaterialService;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    public ResponseEntity<?> insert(@RequestBody @Valid MaterialRequestDTO materialRequestDTO) {
        log.info("Requisição de Inserção de Material");

        try {

            PersonModel person = personRepository.findByDocument(materialRequestDTO.person().document())
                    .orElseThrow(() -> new RuntimeException(
                            "Usuário não encontrado com o documento: " + materialRequestDTO.person().document()
                    ));
            Long idPerson = person.getIdPerson();


            MaterialDTO materialDTO = new MaterialDTO(
                    null,
                    idPerson,
                    materialRequestDTO.material().materialCode(),
                    materialRequestDTO.material().materialName(),
                    materialRequestDTO.material().source(),
                    LocalDate.now(),
                    null
            );

            BaseResponse savedMaterialDTO = materialService.save(materialDTO);
            savedMaterialDTO.setRequestId((materialRequestDTO.requestId()));

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();

            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                    accessModel.getLogin(),
                    savedMaterialDTO.getRequestId(),
                    materialDTO,
                    materialRequestDTO,
                    LocalDateTime.now()
            );

            auditoryProducer.sendAuditory(rabbitMQDTO);

            return ResponseEntity
                    .status(Optional.ofNullable(savedMaterialDTO.getHttpStatus()).orElse(HttpStatus.OK))
                    .body(savedMaterialDTO);

        } catch (ResponseStatusException responseStatusException) {
            BaseResponse erro = new BaseResponse(
                    materialRequestDTO.requestId(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    responseStatusException.getReason(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(erro);

        } catch (Exception exception) {
            log.error("Erro inesperado ao inserir material", exception);
            BaseResponse error = new BaseResponse(
                    materialRequestDTO.requestId(),
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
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
    public ResponseEntity<BaseResponse> get(@RequestBody @Valid MaterialRequestDTO getDTO) {
        log.info("Requisição GET de Materiais");

        try {
            List<MaterialModel> materials;

            boolean hasDocument = false;
            if (getDTO.person() != null) {
                String document = getDTO.person().document();
                if (document != null && !document.isBlank()) {
                    hasDocument = true;
                }
            }

            boolean hasMaterialCode = false;
            if (getDTO.material() != null) {
                String materialCode = getDTO.material().materialCode();
                if (materialCode != null && !materialCode.isBlank()) {
                    hasMaterialCode = true;
                }
            }


            if (!hasDocument && !hasMaterialCode) {
                materials = materialService.findAll();

            } else if (hasDocument && !hasMaterialCode) {
                materials = materialService.findByDocument(getDTO.person().document());

            } else if (hasDocument && hasMaterialCode) {
                materials = materialService.findByDocumentAndMaterialCode(
                        getDTO.person().document(), getDTO.material().materialCode()
                );
            } else {
                return ResponseEntity.badRequest().body(new BaseResponse(
                        getDTO.requestId(),
                        OperationCode.INVALID_RequestValue.getCode(),
                        "É obrigatório informar também o documento ao buscar por materialCode.",
                        null,
                        HttpStatus.BAD_REQUEST
                ));
            }

            if (materials.isEmpty()) {
                return ResponseEntity.ok(new BaseResponse(
                        getDTO.requestId(),
                        OperationCode.MATERIAL_NotFound.getCode(),
                        "Nenhum material encontrado",
                        null,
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
            return ResponseEntity.status(responseStatusException.getStatusCode())
                    .body(new BaseResponse(getDTO.requestId(), OperationCode.INTERNAL_ServerError.getCode(),
                            responseStatusException.getReason(), null, OperationCode.INTERNAL_ServerError.getHttpStatus()));

        } catch (Exception exception) {
            log.error("Erro no GET de Material", exception);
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
    public ResponseEntity<BaseResponse> update(@RequestBody @Valid MaterialRequestDTO materialDTO) {
        log.info("Requisição UPDATE de Material para documento {}", materialDTO.person().document());
        try {
            BaseResponse response = materialService.update(materialDTO.person().document(), materialDTO);
            return ResponseEntity.status(response.getHttpStatus()).body(response);
        } catch (ResponseStatusException responseStatusException) {
            return ResponseEntity.status(responseStatusException.getStatusCode()).body(new BaseResponse(
                    null,
                    OperationCode.INTERNAL_ServerError.getCode(),
                    responseStatusException.getReason(),
                    null,
                    OperationCode.INTERNAL_ServerError.getHttpStatus()
            ));
        } catch (Exception exception) {
            log.error("Erro ao atualizar material para documento {}", materialDTO.person().document(), exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponse(
                    null,
                    OperationCode.INTERNAL_ServerError.getCode(),
                    OperationCode.INTERNAL_ServerError.getDescription(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR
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
    public ResponseEntity<BaseResponse> delete(@RequestBody @Valid MaterialRequestDTO deleteDTO) {
        log.info("Requisição DELETE de Material para o documento {}", deleteDTO.person().document());

        try {
            String materialCode = deleteDTO.material().materialCode();
            BaseResponse response = materialService.deleteMaterial(deleteDTO.person().document(), deleteDTO.material().materialCode(), deleteDTO.requestId());
            return ResponseEntity.status(response.getHttpStatus()).body(response);

        } catch (ResponseStatusException responseStatusException) {
            BaseResponse erro = new BaseResponse(
                    deleteDTO.requestId(), OperationCode.INTERNAL_ServerError.getCode(),
                    responseStatusException.getReason(), null, OperationCode.INTERNAL_ServerError.getHttpStatus()
            );

            return ResponseEntity.status(responseStatusException.getStatusCode()).body(erro);

        } catch (Exception exception) {
            log.error("Erro ao deletar material para documento {}", deleteDTO.person().document(), exception);
            BaseResponse erro = new BaseResponse(
                    deleteDTO.requestId(),
                    OperationCode.INTERNAL_ServerError.getCode(), OperationCode.INTERNAL_ServerError.getDescription(),
                    null, OperationCode.INTERNAL_ServerError.getHttpStatus()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
        }
    }


}
