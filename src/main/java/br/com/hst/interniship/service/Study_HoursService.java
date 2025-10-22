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

    public BaseResponse findStudyHours(@Valid StudyHoursGetDTO dto) {
        if (dto.requestID() == null || dto.requestID().isBlank()) {
            return new BaseResponse(
                    dto.requestID(),
                    OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                    OperationCode.ARGUMENT_NullOrEmpty.getDescription(),
                    null,
                    OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
            );
        }

        if (dto.requestID().length() > 32){
            return new BaseResponse(
                    dto.requestID(),
                    OperationCode.VARIABLE_MAX_CHARACTER.getCode(),
                    OperationCode.VARIABLE_MAX_CHARACTER.getDescription(),
                    null,
                    OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus()
            );
        }

        if (dto.person() == null || dto.person().document() == null || dto.person().document().isBlank()) {
            return new BaseResponse(
                    dto.requestID(),
                    OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                    OperationCode.ARGUMENT_NullOrEmpty.getDescription(),
                    null,
                    OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
            );
        }

        String document = dto.person().document();
        logger.info("Buscando horas de estudo para document={}", document);

        if (dto.person().document().length() > 32){
            return new BaseResponse(
                    dto.requestID(),
                    OperationCode.VARIABLE_MAX_CHARACTER.getCode(),
                    OperationCode.VARIABLE_MAX_CHARACTER.getDescription(),
                    null,
                    OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus()
            );
        }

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

        List<Study_HoursModel> studyHours;

        if (dto.material() != null && dto.material().materialCode() != null && !dto.material().materialCode().isBlank()) {
            Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(dto.material().materialCode());
            if (materialOpt.isEmpty()) {
                return new BaseResponse(
                        dto.requestID(),
                        OperationCode.MATERIAL_NotFound.getCode(),
                        OperationCode.MATERIAL_NotFound.getDescription(),
                        null,
                        OperationCode.MATERIAL_NotFound.getHttpStatus()
                );
            }
            studyHours = study_hoursRepository.findByPersonAndMaterial(personOpt.get(), materialOpt.get());
        } else {
            studyHours = study_hoursRepository.findByPerson(personOpt.get());
        }

        if (studyHours.isEmpty()) {
            return new BaseResponse(
                    dto.requestID(),
                    OperationCode.HOURS_NotFound.getCode(),
                    OperationCode.HOURS_NotFound.getDescription(),
                    null,
                    OperationCode.HOURS_NotFound.getHttpStatus()
            );
        }

        try {
            authService.findByRequestID(dto.requestID());
        } catch (Exception e) {
            return new BaseResponse(
                    dto.requestID(),
                    OperationCode.INVALID_RequestValue.getCode(),
                    OperationCode.INVALID_RequestValue.getDescription(),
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
        } catch (Exception ignored) {
        }

        return new BaseResponse(
                dto.requestID(),
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Horas encontradas com sucesso",
                studyHours,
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
        return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "Document não pode ser vazio.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
    }

    if (document.length() > 32) {
        return new BaseResponse(requestID, OperationCode.VARIABLE_MAX_CHARACTER.getCode(), "Document tem mais de 32 caracteres.", null, OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
    }

    if (requestID == null || requestID.isBlank()) {
        return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "requestID não pode ser vazio.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
    }

    if (requestID.length() > 7) {
        return new BaseResponse(requestID, OperationCode.VARIABLE_MAX_CHARACTER.getCode(), "RequestID tem mais de 6 caracteres.", null, OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
    }

    if (materialCode == null || materialCode.isBlank()) {
        return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "MaterialCode não pode ser vazio.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
    }

    if (materialCode.length() > 3) {
        return new BaseResponse(requestID, OperationCode.VARIABLE_MAX_CHARACTER.getCode(), "materialCode tem mais de 3 caracteres.", null, OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
    }

    if (hours <= 0) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "A quantidade de horas deve ser maior que zero.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
    }

    if(hours == null){
        return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "A quantidade de horas não deve ser null.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
    }

    try {
        authService.findByRequestID(requestID);
    } catch (Exception e) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "Invalid Request Value", null, OperationCode.INVALID_RequestValue.getHttpStatus());
    }

    Optional<PersonModel> personOpt = personRepository.findByDocument(document);
    if (personOpt.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.PERSON_NotFound.getCode(), OperationCode.PERSON_NotFound.getDescription(), null, OperationCode.PERSON_NotFound.getHttpStatus());
    }

    Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
    if (materialOpt.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.MATERIAL_NotFound.getCode(), OperationCode.MATERIAL_NotFound.getDescription(), null, OperationCode.MATERIAL_NotFound.getHttpStatus());
    }

    Optional<Study_HoursModel> existingOpt = study_hoursRepository.findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get());

    Study_HoursModel studyhours;
    if (dto.hours() > 9999) {
        return new BaseResponse(requestID, OperationCode.HOURS_MAX_RANGE.getCode(), OperationCode.HOURS_MAX_RANGE.getDescription(), null, OperationCode.HOURS_MAX_RANGE.getHttpStatus());
    }

    if (existingOpt.isPresent()) {
        Double existingHours = existingOpt.get().getHours();
        if (existingHours > 9999) {
            return new BaseResponse(requestID, OperationCode.HOURS_MAX_RANGE.getCode(), OperationCode.HOURS_MAX_RANGE.getDescription(), null, OperationCode.HOURS_MAX_RANGE.getHttpStatus());
        }

        studyhours = existingOpt.get();
        studyhours.setHours(studyhours.getHours() + hours);
    } else {
        studyhours = new Study_HoursModel();
        studyhours.setPerson(personOpt.get());
        studyhours.setMaterial(materialOpt.get());
        studyhours.setHours(hours);
    }

    Study_HoursModel saved = study_hoursRepository.save(studyhours);

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    AccessModel accessModel = (AccessModel) authentication.getPrincipal();

    RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(accessModel.getLogin(), dto.requestID(), studyhours, dto, LocalDateTime.now());
    try {
        auditoryProducer.sendAuditory(rabbitMQDTO);
    } catch (Exception ex) {
        logger.warn("Falha ao enviar mensagem de Inserção de Horas de Estudo para RabbitMQ: {}", ex.getMessage());
    }

    return new BaseResponse(requestID, OperationCode.SUCCESSFUL_Operation.getCode(), OperationCode.SUCCESSFUL_Operation.getDescription(), null, OperationCode.SUCCESSFUL_Operation.getHttpStatus());
}

    public BaseResponse delete(@Valid StudyHoursDeleteDTO dto) {
        String requestID = dto.requestID();
        String document = dto.person() != null ? dto.person().document() : null;
        String materialCode = dto.material() != null ? dto.material().materialCode() : null;
        Double hours = dto.hours();

        if (document == null || document.isBlank()) {
            return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "Document não pode ser vazio.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
        }

        if (document.length() > 32) {
            return new BaseResponse(requestID, OperationCode.VARIABLE_MAX_CHARACTER.getCode(), "Document tem mais de 32 caracteres.", null, OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
        }

        if (requestID == null || requestID.isBlank()) {
            return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "requestID não pode ser vazio.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
        }

        if (requestID.length() > 7) {
            return new BaseResponse(requestID, OperationCode.VARIABLE_MAX_CHARACTER.getCode(), "RequestID tem mais de 6 caracteres.", null, OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
        }

        if (materialCode != null && materialCode.length() > 3) {
            return new BaseResponse(requestID, OperationCode.VARIABLE_MAX_CHARACTER.getCode(), "materialCode tem mais de 3 caracteres.", null, OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus());
        }

        if (hours != null && hours <= 0) {
            return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "A quantidade de horas deve ser maior que zero.", null, OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        if (hours != null && hours > 9999) {
            return new BaseResponse(requestID, OperationCode.HOURS_MAX_RANGE.getCode(), OperationCode.HOURS_MAX_RANGE.getDescription(), null, OperationCode.HOURS_MAX_RANGE.getHttpStatus());
        }

        if (hours == null && (materialCode != null && !materialCode.isBlank())) {
            return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "A quantidade de horas não deve ser null.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
        }

        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "Invalid Request Value", null, OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            return new BaseResponse(requestID, OperationCode.PERSON_NotFound.getCode(), OperationCode.PERSON_NotFound.getDescription(), null, OperationCode.PERSON_NotFound.getHttpStatus());
        }

        if (materialCode != null && !materialCode.isBlank()) {
            Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
            if (materialOpt.isEmpty()) {
                return new BaseResponse(requestID, OperationCode.MATERIAL_NotFound.getCode(), OperationCode.MATERIAL_NotFound.getDescription(), null, OperationCode.MATERIAL_NotFound.getHttpStatus());
            }
        }

        if ((materialCode == null || materialCode.isBlank()) && hours == null) {
            return deleteAllByDocument(document, requestID);
        }

        if (hours == null) {
            return deleteByDocumentAndCode(document, materialCode, requestID);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccessModel accessModel = (AccessModel) authentication.getPrincipal();

        RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(accessModel.getLogin(), dto.requestID(), dto, hours, LocalDateTime.now());
        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
        } catch (Exception ex) {
            logger.warn("Falha ao enviar mensagem de Exclusão de Horas de Estudo para RabbitMQ: {}", ex.getMessage());
        }

        return deleteSpecificHours(document, materialCode, hours, requestID);
    }


    public BaseResponse deleteAllByDocument(String document, String requestID) {
    try {
        authService.findByRequestID(requestID);
    } catch (Exception e) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "RequestID inválido ou não encontrado", null, OperationCode.INVALID_RequestValue.getHttpStatus());
    }

    Optional<PersonModel> personOpt = personRepository.findByDocument(document);
    if (personOpt.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.PERSON_NotFound.getCode(), "Pessoa não encontrada", null, OperationCode.PERSON_NotFound.getHttpStatus());
    }

    List<Study_HoursModel> studyHours = study_hoursRepository.findByPerson(personOpt.get());
    if (studyHours.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.HOURS_NotFound.getCode(), "Nenhuma hora encontrada para o documento informado.", null, OperationCode.HOURS_NotFound.getHttpStatus());
    }

    study_hoursRepository.deleteAll(studyHours);
    return new BaseResponse(requestID, OperationCode.SUCCESSFUL_Operation.getCode(), "Horas deletadas com sucesso", null, OperationCode.SUCCESSFUL_Operation.getHttpStatus());
}

public BaseResponse deleteByDocumentAndCode(String document, String materialCode, String requestID) {
    try {
        authService.findByRequestID(requestID);
    } catch (Exception e) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "RequestID inválido ou não encontrado", null, OperationCode.INVALID_RequestValue.getHttpStatus());
    }

    Optional<PersonModel> personOpt = personRepository.findByDocument(document);
    if (personOpt.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.PERSON_NotFound.getCode(), "Pessoa não encontrada", null, OperationCode.PERSON_NotFound.getHttpStatus());
    }

    Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
    if (materialOpt.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "Material inválido", null, OperationCode.INVALID_RequestValue.getHttpStatus());
    }

    Optional<Study_HoursModel> studyHours = study_hoursRepository.findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get());
    if (studyHours.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.HOURS_NotFound.getCode(), "Nenhuma hora encontrada para os parâmetros informados.", null, OperationCode.HOURS_NotFound.getHttpStatus());
    }

    study_hoursRepository.delete(studyHours.get());
    return new BaseResponse(requestID, OperationCode.SUCCESSFUL_Operation.getCode(), "Horas deletadas com sucesso", null, OperationCode.SUCCESSFUL_Operation.getHttpStatus());
}

public BaseResponse deleteSpecificHours(String document, String materialCode, Double hours, String requestID) {
    try {
        authService.findByRequestID(requestID);
    } catch (Exception e) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "RequestID inválido ou não encontrado", null, OperationCode.INVALID_RequestValue.getHttpStatus());
    }

    if (hours == null || hours <= 0) {
        return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "A quantidade de horas a remover deve ser maior que zero.", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
    }

    Optional<PersonModel> personOpt = personRepository.findByDocument(document);
    Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);

    if (personOpt.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "Pessoa ou material inválidos", null, OperationCode.INVALID_RequestValue.getHttpStatus());
    }

    if (materialOpt.isEmpty()){
        return new BaseResponse(requestID, OperationCode.ARGUMENT_NullOrEmpty.getCode(), "Pessoa ou material inválidos", null, OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus());
    }

    Optional<Study_HoursModel> studyHours = study_hoursRepository.findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get());
    if (studyHours.isEmpty()) {
        return new BaseResponse(requestID, OperationCode.HOURS_NotFound.getCode(), "Nenhuma hora encontrada para os parâmetros informados.", null, OperationCode.HOURS_NotFound.getHttpStatus());
    }

    Study_HoursModel model = studyHours.get();
    if (model.getHours() < hours) {
        return new BaseResponse(requestID, OperationCode.INVALID_RequestValue.getCode(), "Horas a remover maiores que as registradas", null, OperationCode.INVALID_RequestValue.getHttpStatus());
    }

    model.setHours(model.getHours() - hours);
    if (model.getHours() == 0) {
        study_hoursRepository.delete(model);
    } else {
        study_hoursRepository.save(model);
    }

    return new BaseResponse(requestID, OperationCode.SUCCESSFUL_Operation.getCode(), "Horas removidas com sucesso", model, OperationCode.SUCCESSFUL_Operation.getHttpStatus());
}}
