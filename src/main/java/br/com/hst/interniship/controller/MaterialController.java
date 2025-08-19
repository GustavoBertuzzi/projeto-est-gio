package br.com.hst.interniship.controller;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialGetResponse;
import br.com.hst.interniship.model.dto.materialDTO.MaterialRequestDTO;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.service.BaseResponse;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.hst.interniship.service.MaterialService;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/material")
public class MaterialController {

    private static final Logger log = LoggerFactory.getLogger(MaterialController.class);

    @Autowired
    PersonRepository personRepository;
    @Autowired
    MaterialService materialService;

    //Salvar Material estudado (/material/insert)
    @PostMapping("/insert")
    public ResponseEntity<?> insert(@RequestBody @Valid MaterialRequestDTO materialRequestDTO) {
        log.info("Requisição de Inserção de Material");

        try {
            Long idPerson = personRepository.findByDocument(materialRequestDTO.person().document())
                    .orElseThrow(null).getIdPerson();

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
