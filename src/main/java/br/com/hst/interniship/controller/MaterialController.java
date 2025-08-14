package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialGetResponse;
import br.com.hst.interniship.model.dto.materialDTO.MaterialRequestDTO;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/material")
public class MaterialController {

    private static final Logger log = LoggerFactory.getLogger(MaterialController.class);

    @Autowired
    MaterialService materialService;

    //Salvar Material estudado (/material/insert)
    @PostMapping("/insert")
    public ResponseEntity<?> insert(@RequestBody @Valid MaterialDTO materialDTO) {
        log.info("Requisição de Inserção de Material");
        try {
            BaseResponse savedMaterialDTO = materialService.save(materialDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMaterialDTO);
        } catch (Exception exception) {
            log.warn("Falha ao inserir material", exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("Erro", "INSERT MATERIAL - Material já cadastrado ou inserção inválida"));
        }
    }


    //Trazer Material estudado (/material/get)
    @GetMapping("/get")
    public ResponseEntity<?> get(@RequestParam(required = false) String document) {
        log.info("Requisição GET de Materiais");

        try {
            List<MaterialModel> materials;

            //GET de Materiais individuais pelo DOCUMENT
            //ELSE GET de todos os materiais
            if (document != null && !document.isBlank()) {
                materials = materialService.findByDocument(document);
            } else {
                materials = materialService.findAll();
            }

            return ResponseEntity.ok(materials);
        } catch (ResponseStatusException responseStatusException) {
            return ResponseEntity.status(responseStatusException.getStatusCode())
                    .body(Map.of("Erro - 'ResponseStatusException'", responseStatusException.getReason()));

        } catch (Exception exception) {
            log.error("Erro no GET de Material");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("Erro", "Falha na requisição GET MATERIAL"));
        }
    }



    //Atualizar Material estudado (/material/update)
    @PutMapping("/update/{idMaterial}")
    public ResponseEntity<?> update(@PathVariable Long idMaterial, @RequestBody @Valid MaterialDTO materialDTO) {
        log.info("Requisição de Atualização de Material");

        try {
            MaterialDTO updatedMaterialDTO = materialService.update(idMaterial, materialDTO);
            return ResponseEntity.ok(updatedMaterialDTO);
        } catch (ResponseStatusException responseStatusException) {
            log.warn("Material com id {} não encontrado", idMaterial);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("Erro", responseStatusException.getMessage()));
        } catch (Exception exception) {
            log.warn("Erro ao atualizar material de id {}", idMaterial);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "Erro", "Erro em processamento de UPDATE MATERIAL"
            ));
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteMaterial(@RequestBody @Valid MaterialDeleteDTO materialDeleteDTO) {
        log.info("Requisição DELETE de Material: document={}, materialCode={}", materialDeleteDTO.login(), materialDeleteDTO.materialCode());

        try {
            materialService.deleteMaterial(materialDeleteDTO.login(), materialDeleteDTO.materialCode());
            return ResponseEntity.ok(Map.of("Mensagem", "Material removido com sucesso"));
        } catch (ResponseStatusException responseStatusException) {
            return ResponseEntity.status(responseStatusException.getStatusCode())
                    .body(Map.of("Erro", responseStatusException.getReason()));
        } catch (Exception exception) {
            log.error("Erro no DELETE de Material", exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("Erro", "Falha ao excluir material(is)"));
        }
    }


}
