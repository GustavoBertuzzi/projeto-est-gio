package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.StudyHoursDTO;
import br.com.hst.interniship.model.dto.StudyHoursDeleteDTO;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import br.com.hst.interniship.model.Study_HoursModel;
import br.com.hst.interniship.service.Study_HoursService;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/study")

public class Study_HoursController {

    private static final Logger logger = LoggerFactory.getLogger(Study_HoursController.class);

    private Study_HoursService study_HoursService;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private MaterialRepository materialRepository;

    public Study_HoursController (Study_HoursService study_HoursService){
        this.study_HoursService = study_HoursService;
    }

    //Salvar Horas de Estudo  (/study/launch)
    @PostMapping("/launch")
    public ResponseEntity<?> launch(@RequestBody @Valid StudyHoursDTO studyHoursDTO) {
        logger.info("Recebida requisição para salvar horas de estudo");
        try {
            Study_HoursModel created = study_HoursService.addHours(
                    studyHoursDTO.document(),
                    studyHoursDTO.materialCode(),
                    studyHoursDTO.hours()
            );
            logger.debug("Horas de estudo lançadas com sucesso");
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            Optional<PersonModel> documento = personRepository.findByDocument(studyHoursDTO.document());
            Optional<MaterialModel> materialcode = materialRepository.findByMaterialCode(studyHoursDTO.materialCode());

            if (studyHoursDTO.document() == null || studyHoursDTO.document().isBlank()){
                logger.error("Document está vazio. Verificar.");
                return ResponseEntity.status(500).body("Document está vazio. Verificar.");
            }
            if(!documento.isPresent()){
                logger.error("Document informado não está vinculado a alguma Person. Verificar.");
                return ResponseEntity.status(500).body("Document informado não está vinculado a alguma Person. Verificar.");
            }
            if (studyHoursDTO.materialCode() == null || studyHoursDTO.materialCode().isBlank()){
                logger.error("MaterialCode não existe ou está vazio. Verificar.");
                return ResponseEntity.status(500).body("MaterialCode não existe ou está vazio. Verificar.");
            }
            if(!materialcode.isPresent()){
                logger.error("MaterialCode informado não está vinculado a algum Material. Verificar.");
                return ResponseEntity.status(500).body("MaterialCode informado não está vinculado a algum Material. Verificar.");
            }
            logger.error("Erro ao lançar horas de estudo. MaterialCode ou Document estão errados.", e);
            return ResponseEntity.status(500).body("Erro ao lançar horas de estudo. MaterialCode ou Document estão errados.");
        }
    }

    //Apagar Horas de Estudo  (/study/delete)
    /*Validar se o código do material e o documento da pessoa já existem na base e se já estão relacionados
		- Se receber apenas o document, apagar todos as horas daquela pessoa*/
    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestBody @Valid StudyHoursDeleteDTO studyHoursDeleteDTO) {
        logger.info("Recebida requisição para deletar horas de estudo");
        try {
            study_HoursService.deleteByDocumentAndCode(studyHoursDeleteDTO.document(), studyHoursDeleteDTO.materialCode());
            logger.debug("Horas de estudo deletadas com sucesso");
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Erro ao deletar horas de estudo", e);
            return ResponseEntity.status(500).body("Erro interno no delete de horas");
        }
    }

    //Trazer Material estudado (/study/get)
    @GetMapping("/get")
    public ResponseEntity<?> get() {
        logger.info("Recebida requisição para trazer todas as horas de estudo");
        try {
            List<Study_HoursModel> horas = study_HoursService.findAll();
            logger.debug("Horas de estudo mostradas com sucesso. Quantidade: {}", horas.size());
            return ResponseEntity.ok(horas);

        } catch (Exception e) {
            logger.error("Erro ao trazer horas de estudo", e);
            return ResponseEntity.status(500).body("Erro interno no get de horas");
        }
    }


    @GetMapping("/get/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id){
        logger.info("Recebida requisição para trazer todas as horas de estudo do id:" + id);
        try {
            logger.debug("Horas de estudo mostradas com sucesso");
            return study_HoursService.findById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            logger.error("Erro ao trazer horas de estudo", e);
            return ResponseEntity.status(500).body("Erro interno no get de horas com id");
        }
    }
}
