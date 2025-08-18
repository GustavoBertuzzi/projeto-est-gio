package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.StudyHoursDTO;
import br.com.hst.interniship.model.dto.StudyHoursDeleteDTO;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.service.BaseResponse;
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
        logger.info("Recebida requisição para salvar horas de estudo: {}", studyHoursDTO);

        if (studyHoursDTO.document() == null || studyHoursDTO.document().isBlank()) {
            logger.error("Falha de validação: campo 'document' está vazio ou nulo. DTO recebido: {}", studyHoursDTO);
            return ResponseEntity.badRequest().body("Document está vazio. Verificar.");
        }
        if (studyHoursDTO.materialCode() == null || studyHoursDTO.materialCode().isBlank()) {
            logger.error("Falha de validação: campo 'materialCode' está vazio ou nulo. DTO recebido: {}", studyHoursDTO);
            return ResponseEntity.badRequest().body("MaterialCode está vazio. Verificar.");
        }

        if (personRepository.findByDocument(studyHoursDTO.document()).isEmpty()) {
            logger.error("Validação de integridade: não foi encontrada Person vinculada ao document '{}'. DTO recebido: {}", studyHoursDTO.document(), studyHoursDTO);
            return ResponseEntity.badRequest().body("Document informado não está vinculado a alguma Person. Verificar.");
        }

        if (materialRepository.findByMaterialCode(studyHoursDTO.materialCode()).isEmpty()) {
            logger.error("Validação de integridade: não foi encontrado Material vinculado ao materialCode '{}'. DTO recebido: {}", studyHoursDTO.materialCode(), studyHoursDTO);
            return ResponseEntity.badRequest().body("MaterialCode informado não está vinculado a algum Material. Verificar.");
        }

        try {
            BaseResponse created = study_HoursService.addHours(
                    studyHoursDTO.document(),
                    studyHoursDTO.materialCode(),
                    studyHoursDTO.hours()
            );
            logger.debug("Horas de estudo lançadas com sucesso para document '{}', materialCode '{}'", studyHoursDTO.document(), studyHoursDTO.materialCode());
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            logger.error("Erro inesperado ao lançar horas de estudo. Document='{}', MaterialCode='{}'. DTO completo: {}", studyHoursDTO.document(), studyHoursDTO.materialCode(), studyHoursDTO, e);
            return ResponseEntity.status(500).body("Erro inesperado ao lançar horas de estudo.");
        }
    }

    // Apagar Horas de Estudo (/study/delete)
    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestBody @Valid StudyHoursDeleteDTO studyHoursDeleteDTO) {
        logger.info("Recebida requisição para deletar horas de estudo: {}", studyHoursDeleteDTO);

        // Validação obrigatória: document
        if (studyHoursDeleteDTO.document() == null || studyHoursDeleteDTO.document().isBlank()) {
            logger.error("Falha de validação: campo 'document' está vazio ou nulo. DTO recebido: {}", studyHoursDeleteDTO);
            return ResponseEntity.badRequest().body("Document é obrigatório. Verificar.");
        }

        // Valida se a pessoa existe
        if (personRepository.findByDocument(studyHoursDeleteDTO.document()).isEmpty()) {
            logger.error("Validação de integridade: não foi encontrada Person vinculada ao document '{}'. DTO recebido: {}", studyHoursDeleteDTO.document(), studyHoursDeleteDTO);
            return ResponseEntity.badRequest().body("Document informado não está vinculado a nenhuma Person. Verificar.");
        }

        try {
            // Caso só tenha document apaga todas as horas da pessoa
            if ((studyHoursDeleteDTO.materialCode() == null || studyHoursDeleteDTO.materialCode().isBlank())
                    && studyHoursDeleteDTO.hours() == null) {
                study_HoursService.deleteAllByDocument(studyHoursDeleteDTO.document());
                logger.debug("Todas as horas de estudo apagadas para Document='{}'.", studyHoursDeleteDTO.document());
                return ResponseEntity.noContent().build();
            }

            // Caso tenha document + materialCode mas não tenha hours apaga td
            if (studyHoursDeleteDTO.hours() == null) {
                if (materialRepository.findByMaterialCode(studyHoursDeleteDTO.materialCode()).isEmpty()) {
                    logger.error("Validação de integridade: MaterialCode '{}' não encontrado. DTO recebido: {}", studyHoursDeleteDTO.materialCode(), studyHoursDeleteDTO);
                    return ResponseEntity.badRequest().body("MaterialCode informado não está vinculado a nenhum Material. Verificar.");
                }

                study_HoursService.deleteByDocumentAndCode(studyHoursDeleteDTO.document(), studyHoursDeleteDTO.materialCode());
                logger.debug("Todas as horas para Document='{}' e MaterialCode='{}' foram apagadas.", studyHoursDeleteDTO.document(), studyHoursDeleteDTO.materialCode());
                return ResponseEntity.noContent().build();
            }

            // Caso tenha document + materialCode + hours apaga horas específicas
            if (materialRepository.findByMaterialCode(studyHoursDeleteDTO.materialCode()).isEmpty()) {
                logger.error("Validação de integridade: MaterialCode '{}' não encontrado. DTO recebido: {}", studyHoursDeleteDTO.materialCode(), studyHoursDeleteDTO);
                return ResponseEntity.badRequest().body("MaterialCode informado não está vinculado a nenhum Material. Verificar.");
            }

            study_HoursService.deleteSpecificHours(studyHoursDeleteDTO.document(), studyHoursDeleteDTO.materialCode(), studyHoursDeleteDTO.hours());
            logger.debug("Horas específicas removidas. Document='{}', MaterialCode='{}', Hours={}", studyHoursDeleteDTO.document(), studyHoursDeleteDTO.materialCode(), studyHoursDeleteDTO.hours());
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            logger.error("Erro inesperado ao deletar horas de estudo. DTO recebido: {}", studyHoursDeleteDTO, e);
            return ResponseEntity.status(500).body("Erro interno no delete de horas.");
        }
    }


    // Trazer Material estudado (/study/get)
    @GetMapping("/get")
    public ResponseEntity<?> get() {
        logger.info("Recebida requisição para trazer todas as horas de estudo");
        try {
            List<Study_HoursModel> horas = study_HoursService.findAll();
            logger.debug("Consulta concluída: {} registros de horas de estudo encontrados.", horas.size());
            return ResponseEntity.ok(horas);
        } catch (Exception e) {
            logger.error("Erro inesperado ao buscar todas as horas de estudo", e);
            return ResponseEntity.status(500).body("Erro interno no get de horas");
        }
    }


    @GetMapping("/get/{document}")
    public ResponseEntity<?> getById(@PathVariable String document){
        logger.info("Recebida requisição para trazer todas as horas de estudo do documento:" + document);
        try {
            Optional<PersonModel> personOpt = personRepository.findByDocument(document);

            if (personOpt.isEmpty()) {
                logger.warn("Nenhuma pessoa encontrada com documento: " + document);
                return ResponseEntity.notFound().build();
            }

            PersonModel person = personOpt.get();
            List<Study_HoursModel> studyHours = study_HoursService.findByPerson(person);

            logger.debug("Horas de estudo mostradas com sucesso");
            return ResponseEntity.ok(studyHours);

        } catch (Exception e) {
            logger.error("Erro ao trazer horas de estudo", e);
            return ResponseEntity.status(500).body("Erro interno no get de horas com documento");
        }
    }

}
