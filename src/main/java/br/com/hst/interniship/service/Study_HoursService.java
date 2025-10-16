package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.*;
import br.com.hst.interniship.model.dto.StudyHoursAddDTO;
import br.com.hst.interniship.model.dto.StudyHoursDeleteDTO;
import br.com.hst.interniship.model.dto.StudyHoursGetDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class Study_HoursService {

    @Autowired
    AuditoryProducer auditoryProducer;

    @Autowired
    private AuthService authService;

    private static final Logger logger = LoggerFactory.getLogger(Study_HoursService.class);

    private final Study_HoursRepository study_hoursRepository;
    private final MaterialRepository materialRepository;
    private final PersonRepository personRepository;

    public Study_HoursService(AuthService authService,
                              Study_HoursRepository study_hoursRepository,
                              MaterialRepository materialRepository,
                              PersonRepository personRepository) {
        this.study_hoursRepository = study_hoursRepository;
        this.materialRepository = materialRepository;
        this.personRepository = personRepository;
        this.authService = authService;
    }

    // ========================================================
    // FIND STUDY HOURS
    // ========================================================

    public BaseResponse findStudyHours(@Valid StudyHoursGetDTO dto) {

        if (dto.person() != null && dto.person().document() != null) {
            String document = dto.person().document();
            logger.info("Buscando horas de estudo para document={}", document);

            Optional<PersonModel> personOpt = personRepository.findByDocument(document);
            if (personOpt.isEmpty()) {
                logger.warn("Nenhuma pessoa encontrada para document={}", document);
                return new BaseResponse(
                        dto.requestID(),
                        OperationCode.PERSON_NotFound.getCode(),
                        OperationCode.PERSON_NotFound.getDescription(),
                        null,
                        OperationCode.PERSON_NotFound.getHttpStatus()
                );
            }

            List<Study_HoursModel> studyHours = study_hoursRepository.findByPerson(personOpt.get());
            if (studyHours.isEmpty()) {
                return new BaseResponse(
                        dto.requestID(),
                        OperationCode.HOURS_NotFound.getCode(),
                        OperationCode.HOURS_NotFound.getDescription(),
                        null,
                        OperationCode.HOURS_NotFound.getHttpStatus()
                );
            }

            // ✅ Só agora valida o requestID
            try {
                authService.findByRequestID(dto.requestID());
            } catch (Exception e) {
                return new BaseResponse(
                        dto.requestID(),
                        OperationCode.INVALID_RequestValue.getCode(),
                        "RequestID inválido ou não encontrado",
                        null,
                        OperationCode.INVALID_RequestValue.getHttpStatus()
                );
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();

            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                    accessModel.getLogin(),
                    dto.requestID(),
                    dto,
                    studyHours,
                    LocalDateTime.now()
            );

            try {
                auditoryProducer.sendAuditory(rabbitMQDTO);
                logger.warn("Enviando mensagem de Get de Horas de Estudo para RabbitMQ com sucesso");
            } catch (Exception ex) {
                logger.warn("Falha ao enviar mensagem de Get de Horas de Estudo para RabbitMQ: {}", ex.getMessage());
            }

            return new BaseResponse(
                    dto.requestID(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    "Horas encontradas com sucesso",
                    studyHours,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
        }

        logger.info("Buscando todas as horas de estudo...");
        List<Study_HoursModel> result = study_hoursRepository.findAll();
        logger.debug("Consulta concluída: {} registros encontrados.", result.size());

        return new BaseResponse(
                dto.requestID(),
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Horas encontradas com sucesso",
                result,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus()
        );
    }

    public BaseResponse addHours(StudyHoursAddDTO dto) {
        String requestID = dto.requestID();
        String document = dto.person().document();
        String materialCode = dto.material().materialCode();
        Double hours = dto.hours();

        logger.info("Lançando horas via DTO: document={}, materialCode={}, hours={}, requestID={}", document, materialCode, hours, requestID);

        if (document == null || document.isBlank()) {
            logger.error("Falha: document vazio");
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "Document não pode ser vazio.",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        if (document.length() > 32){
            logger.error("Falha: document com mais de 32 caracteres");
            return new BaseResponse(
                    requestID,
                    OperationCode.VARIABLE_MAX_CHARACTER.getCode(),
                    "Document tem mais de 32 caracteres.",
                    null,
                    OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
        }

        if(requestID == null || requestID.isBlank()){
            logger.error("Falha: requestID vazio");
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "requestID não pode ser vazio.",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        if (requestID.length() > 7){
            logger.error("Falha: RequestID com mais de 6 caracteres");
            return new BaseResponse(
                    requestID,
                    OperationCode.VARIABLE_MAX_CHARACTER.getCode(),
                    "RequestID tem mais de 6 caracteres.",
                    null,
                    OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
        }

        if (materialCode == null || materialCode.isBlank()) {
            logger.error("Falha: materialCode vazio");
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "MaterialCode não pode ser vazio.",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        if (materialCode.length() > 3){
            logger.error("Falha: materialCode com mais de 3 caracteres");
            return new BaseResponse(
                    requestID,
                    OperationCode.VARIABLE_MAX_CHARACTER.getCode(),
                    "materialCode tem mais de 32 caracteres.",
                    null,
                    OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
        }

        if (hours == null || hours <= 0) {
            logger.error("Falha: quantidade de horas inválida: {}", hours);
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "A quantidade de horas deve ser maior que zero.",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "Invalid Request Value",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            logger.warn("Person não encontrada para document={}", document);
            return new BaseResponse(
                    requestID,
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus());
        }

        Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
        if (materialOpt.isEmpty()) {
            logger.warn("Material não encontrado para materialCode={}", materialCode);
            return new BaseResponse(
                    requestID,
                    OperationCode.MATERIAL_NotFound.getCode(),
                    OperationCode.MATERIAL_NotFound.getDescription(),
                    null,
                    OperationCode.MATERIAL_NotFound.getHttpStatus());
        }

        Optional<Study_HoursModel> existingOpt =
                study_hoursRepository.findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get());

        Study_HoursModel studyhours;
        if(dto.hours() > 9999){
            logger.warn("Quantidade máxima de horas foi atingida: {}", dto.hours());
            return new BaseResponse(
                    requestID,
                    OperationCode.HOURS_MAX_RANGE.getCode(),
                    OperationCode.HOURS_MAX_RANGE.getDescription(),
                    null,
                    OperationCode.HOURS_MAX_RANGE.getHttpStatus());
        }
        if (existingOpt.isPresent()) {
            Double existingHours = existingOpt.get().getHours();
            if (existingHours > 9999) {
                logger.warn("Quantidade máxima de horas foi atingida: {}", existingHours);
                return new BaseResponse(
                        requestID,
                        OperationCode.HOURS_MAX_RANGE.getCode(),
                        OperationCode.HOURS_MAX_RANGE.getDescription(),
                        null,
                        OperationCode.HOURS_MAX_RANGE.getHttpStatus());
            }

            studyhours = existingOpt.get();
            studyhours.setHours(studyhours.getHours() + hours);
            logger.info("Somando horas existentes. Novo total: {}", studyhours.getHours());
        } else {
            studyhours = new Study_HoursModel();
            studyhours.setPerson(personOpt.get());
            studyhours.setMaterial(materialOpt.get());
            studyhours.setHours(hours);
            logger.info("Criando novo registro de horas de estudo.");
        }

        Study_HoursModel saved = study_hoursRepository.save(studyhours);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccessModel accessModel = (AccessModel) authentication.getPrincipal();

        RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                accessModel.getLogin(),
                dto.requestID(),
                studyhours,
                dto,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            logger.warn("Enviando mensagem de Inserção de Horas de Estudo para RabbitMQ com sucesso");
        } catch (Exception ex) {
            logger.warn("Falha ao enviar mensagem de Inserção de Horas de Estudo para RabbitMQ: {}", ex.getMessage());
        }

        Map<String, Object> responseMap = new LinkedHashMap<>();
        responseMap.put("requestID", "REQ-" + saved.getId_study_hours());
        responseMap.put("person", Map.of("document", saved.getPerson().getDocument()));
        responseMap.put("material", Map.of("materialCode", saved.getMaterial().getMaterialCode()));
        responseMap.put("hours", saved.getHours());

        return new BaseResponse(
                requestID,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                null,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    // ========================================================
    // DELETE METHODS (mantidos idênticos, pois validações já são coerentes)
    // ========================================================

    public BaseResponse delete(@Valid StudyHoursDeleteDTO dto) {
        String requestID = dto.requestID();

        if (dto.person() == null || dto.person().document() == null || dto.person().document().isBlank()) {
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "Document não pode ser vazio.",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "RequestID inválido ou não encontrado",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        String document = dto.person().document();
        String materialCode = dto.material() != null ? dto.material().materialCode() : null;
        Double hours = dto.hours();

        if ((materialCode == null || materialCode.isBlank()) && hours == null) {
            return deleteAllByDocument(document, requestID);
        }
        if (hours == null) {
            return deleteByDocumentAndCode(document, materialCode, requestID);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccessModel accessModel = (AccessModel) authentication.getPrincipal();

        RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                accessModel.getLogin(),
                dto.requestID(),
                dto,
                hours,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            logger.warn("Enviando mensagem de Exclusão de Horas de Estudo para RabbitMQ com sucesso");
        } catch (Exception ex) {
            logger.warn("Falha ao enviar mensagem de Exclusão de Horas de Estudo para RabbitMQ: {}", ex.getMessage());
        }

        return deleteSpecificHours(document, materialCode, hours, requestID);
    }

    public BaseResponse deleteAllByDocument(String document, String requestID) {

        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "RequestID inválido ou não encontrado",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus()
            );
        }

        logger.info("Deletando todas as horas para document={}", document);

        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            logger.warn("Nenhuma pessoa encontrada para document={}", document);
            return new BaseResponse(
                    requestID,
                    OperationCode.PERSON_NotFound.getCode(),
                    "Pessoa não encontrada",
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus());
        }

        List<Study_HoursModel> studyHours = study_hoursRepository.findByPerson(personOpt.get());
        if (studyHours.isEmpty()) {
            logger.warn("Nenhuma hora encontrada para document={}", document);
            return new BaseResponse(
                    requestID,
                    OperationCode.HOURS_NotFound.getCode(),
                    "Nenhuma hora encontrada para o documento informado.",
                    null,
                    OperationCode.HOURS_NotFound.getHttpStatus());
        }

        study_hoursRepository.deleteAll(studyHours);
        logger.info("Horas deletadas com sucesso para document={}", document);

        return new BaseResponse(
                requestID,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Horas deletadas com sucesso",
                null,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    public BaseResponse deleteByDocumentAndCode(String document, String materialCode, String requestID) {

        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "RequestID inválido ou não encontrado",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus()
            );
        }

        logger.info("Deletando horas para document={} e materialCode={}", document, materialCode);

        if (materialCode == null || materialCode.isBlank()) {
            return deleteAllByDocument(document, requestID);
        }

        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            logger.warn("Pessoa não encontrada para document={}", document);
            return new BaseResponse(
                    requestID,
                    OperationCode.PERSON_NotFound.getCode(),
                    "Pessoa não encontrada",
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus());
        }

        Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
        if (materialOpt.isEmpty()) {
            logger.warn("Material não encontrado. materialCode={}", materialCode);
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "Material inválido",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        Optional<Study_HoursModel> studyHours = study_hoursRepository.findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get());
        if (studyHours.isEmpty()) {
            logger.warn("Nenhuma hora encontrada para document={} e materialCode={}", document, materialCode);
            return new BaseResponse(
                    requestID,
                    OperationCode.HOURS_NotFound.getCode(),
                    "Nenhuma hora encontrada para os parâmetros informados.",
                    null,
                    OperationCode.HOURS_NotFound.getHttpStatus());
        }

        study_hoursRepository.delete(studyHours.get());
        logger.info("Horas deletadas com sucesso para document={} e materialCode={}", document, materialCode);

        return new BaseResponse(
                requestID,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Horas deletadas com sucesso",
                null,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    public BaseResponse deleteSpecificHours(String document, String materialCode, Double hours, String requestID) {

        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "RequestID inválido ou não encontrado",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus()
            );
        }

        logger.info("Deletando horas específicas: document={}, materialCode={}, hours={}", document, materialCode, hours);

        if (hours == null || hours <= 0) {
            logger.error("Falha: quantidade de horas inválida para remoção: {}", hours);
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "A quantidade de horas a remover deve ser maior que zero.",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);

        if (personOpt.isEmpty() || materialOpt.isEmpty()) {
            logger.warn("Pessoa ou material não encontrados. document={}, materialCode={}", document, materialCode);
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "Pessoa ou material inválidos",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        Optional<Study_HoursModel> studyHours =
                study_hoursRepository.findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get());

        if (studyHours.isEmpty()) {
            logger.warn("Nenhuma hora encontrada para document={} e materialCode={}", document, materialCode);
            return new BaseResponse(
                    requestID,
                    OperationCode.HOURS_NotFound.getCode(),
                    "Nenhuma hora encontrada para os parâmetros informados.",
                    null,
                    OperationCode.HOURS_NotFound.getHttpStatus());
        }

        Study_HoursModel model = studyHours.get();
        if (model.getHours() < hours) {
            logger.error("Horas a remover ({}) maiores que as registradas ({})", hours, model.getHours());
            return new BaseResponse(
                    requestID,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "Horas a remover maiores que as registradas",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        model.setHours(model.getHours() - hours);
        if (model.getHours() == 0) {
            study_hoursRepository.delete(model);
            logger.info("Registro de horas removido completamente para document={}, materialCode={}", document, materialCode);
        } else {
            study_hoursRepository.save(model);
            logger.info("Horas atualizadas: document={}, materialCode={}, novo total={}", document, materialCode, model.getHours());
        }

        return new BaseResponse(
                requestID,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Horas removidas com sucesso",
                model,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }
}
