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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class Study_HoursService {

    @Autowired
    private AuditoryProducer auditoryProducer;
    @Autowired
    private AuthService authService;

    private static final Logger logger = LoggerFactory.getLogger(Study_HoursService.class);

    private final Study_HoursRepository study_hoursRepository;
    private final MaterialRepository materialRepository;
    private final PersonRepository personRepository;
    private Object studyhours;

    public Study_HoursService(AuthService authService,
                              Study_HoursRepository study_hoursRepository,
                              MaterialRepository materialRepository,
                              PersonRepository personRepository) {
        this.study_hoursRepository = study_hoursRepository;
        this.materialRepository = materialRepository;
        this.personRepository = personRepository;
        this.authService = authService;
    }

    public BaseResponse findStudyHours(StudyHoursGetDTO dto) {
        String requestID = dto.requestID();
        String document = dto.person() != null ? dto.person().document() : null;
        String materialCode = dto.material() != null ? dto.material().materialCode() : null;

        // requestID validation
        if (requestID == null || requestID.isBlank()) {
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }
        if (requestID.length() > 7) {
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        }

        // document validation
        if (document == null || document.isBlank()) {
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        }
        if (document.length() > 32) {
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        }

        // materialCode validation
        if (materialCode != null && materialCode.length() > 3) {
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        }

        // check if person exists
        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            return ResponseFactory.error(requestID, OperationCode.PERSON_NotFound);
        }

        List<Study_HoursModel> hoursList;

        if (materialCode == null || materialCode.isBlank()) {
            // return all hours for the document
            hoursList = study_hoursRepository.findAllByPerson(personOpt.get());
        } else {
            Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
            if (materialOpt.isEmpty()) {
                return ResponseFactory.error(requestID, OperationCode.MATERIAL_NotFound);
            }

            Study_HoursModel singleHour = study_hoursRepository
                    .findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get())
                    .orElse(null);
            hoursList = singleHour != null ? List.of(singleHour) : Collections.emptyList();
        }

        // send audit
        sendAudit(requestID, dto, hoursList);

        // empty list validation
        if (hoursList.isEmpty()) {
            return ResponseFactory.error(requestID, OperationCode.HOURS_NotFound);
        }

        // return response
        return ResponseFactory.success(requestID, hoursList);
    }

    public BaseResponse addHours(StudyHoursAddDTO dto) {
        String requestID = dto.requestID();
        String document = dto.person().document();
        String materialCode = dto.material().materialCode();
        Double hours = dto.hours();

        if (document == null || document.isBlank())
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        if (document.length() > 32)
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        if (requestID == null || requestID.isBlank())
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        if (requestID.length() > 7)
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        if (materialCode == null || materialCode.isBlank())
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        if (materialCode.length() > 3)
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        if (hours == null || hours <= 0)
            return ResponseFactory.error(requestID, OperationCode.INVALID_RequestValue);

        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return ResponseFactory.error(requestID, OperationCode.INVALID_RequestValue);
        }

        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty())
            return ResponseFactory.error(requestID, OperationCode.PERSON_NotFound);

        Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
        if (materialOpt.isEmpty())
            return ResponseFactory.error(requestID, OperationCode.MATERIAL_NotFound);

        Optional<Study_HoursModel> existingOpt = study_hoursRepository.findFirstByPersonAndMaterial(personOpt.get(), materialOpt.get());

        if (existingOpt.isPresent()) {
            Study_HoursModel existing = existingOpt.get();
            if (existing.getHours() + hours > 9999) {
                return ResponseFactory.custom(requestID, OperationCode.HOURS_MAX_RANGE,
                        "The maximum number of hours has been added", existing);
            }
            existing.setHours(existing.getHours() + hours);
            study_hoursRepository.save(existing);
            sendAudit(requestID, dto, existing);
            return ResponseFactory.success(requestID, existing);
        } else {
            if (hours > 9999) {
                return ResponseFactory.custom(requestID, OperationCode.HOURS_MAX_RANGE,
                        "The maximum number of hours has been added", null);
            }
            Study_HoursModel model = new Study_HoursModel();
            model.setPerson(personOpt.get());
            model.setMaterial(materialOpt.get());
            model.setHours(hours);
            study_hoursRepository.save(model);
            sendAudit(requestID, dto, model);
            return ResponseFactory.success(requestID, model);
        }
    }

    public BaseResponse delete(@Valid StudyHoursDeleteDTO dto) {
        String requestID = dto.requestID();
        String document = dto.person() != null ? dto.person().document() : null;
        String materialCode = dto.material() != null ? dto.material().materialCode() : null;
        Double hours = dto.hours();

        // ===== INITIAL VALIDATIONS =====
        if (requestID == null || requestID.isBlank())
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        if (requestID.length() > 7)
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        if (document == null || document.isBlank())
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);
        if (document.length() > 32)
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        if (materialCode != null && materialCode.length() > 3)
            return ResponseFactory.error(requestID, OperationCode.VARIABLE_MAX_CHARACTER);
        if (hours != null && (hours <= 0 || hours > 9999))
            return ResponseFactory.error(requestID, hours <= 0 ? OperationCode.INVALID_RequestValue : OperationCode.HOURS_MAX_RANGE);
        if (hours == null && materialCode != null && !materialCode.isBlank())
            return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);

        // ===== AUTHENTICATION VALIDATION =====
        try {
            authService.findByRequestID(requestID);
        } catch (Exception e) {
            return ResponseFactory.error(requestID, OperationCode.INVALID_RequestValue);
        }

        // ===== FIND PERSON =====
        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty())
            return ResponseFactory.error(requestID, OperationCode.PERSON_NotFound);

        PersonModel person = personOpt.get();

        // ===== CASE 1: DELETE ALL (NO MATERIAL, NO HOURS) =====
        if ((materialCode == null || materialCode.isBlank()) && hours == null) {
            List<Study_HoursModel> allHours = study_hoursRepository.findAllByPerson(person);
            if (allHours.isEmpty())
                return ResponseFactory.error(requestID, OperationCode.HOURS_NotFound);

            study_hoursRepository.deleteAll(allHours);
            sendAudit(requestID, dto, allHours);
            return ResponseFactory.success(requestID, "Hours successfully deleted", null);
        }

        // ===== CASE 2: DELETE BY MATERIAL (NO HOURS) =====
        if (hours == null && materialCode != null && !materialCode.isBlank()) {
            Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
            if (materialOpt.isEmpty())
                return ResponseFactory.error(requestID, OperationCode.MATERIAL_NotFound);

            MaterialModel material = materialOpt.get();
            Optional<Study_HoursModel> studyHourOpt = study_hoursRepository.findFirstByPersonAndMaterial(person, material);
            if (studyHourOpt.isEmpty())
                return ResponseFactory.error(requestID, OperationCode.HOURS_NotFound);

            study_hoursRepository.delete(studyHourOpt.get());
            sendAudit(requestID, dto, studyHourOpt.get());
            return ResponseFactory.success(requestID, "Hours successfully deleted", null);
        }

        // ===== CASE 3: DELETE SPECIFIC HOURS =====
        if (hours != null) {
            if (materialCode == null || materialCode.isBlank())
                return ResponseFactory.error(requestID, OperationCode.ARGUMENT_NullOrEmpty);

            Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
            if (materialOpt.isEmpty())
                return ResponseFactory.error(requestID, OperationCode.MATERIAL_NotFound);

            MaterialModel material = materialOpt.get();
            Optional<Study_HoursModel> studyHourOpt = study_hoursRepository.findFirstByPersonAndMaterial(person, material);
            if (studyHourOpt.isEmpty())
                return ResponseFactory.error(requestID, OperationCode.HOURS_NotFound);

            Study_HoursModel model = studyHourOpt.get();
            if (model.getHours() < hours)
                return ResponseFactory.error(requestID, OperationCode.INVALID_RequestValue);

            model.setHours(model.getHours() - hours);
            if (model.getHours() == 0) {
                study_hoursRepository.delete(model);
            } else {
                study_hoursRepository.save(model);
            }

            sendAudit(requestID, dto, model);
            return ResponseFactory.success(requestID, "Hours successfully removed", model);
        }

        // ===== UNEXPECTED CASE =====
        return ResponseFactory.error(requestID, OperationCode.INVALID_RequestValue);
    }

    private void sendAudit(String requestID, Object request, Object data) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();
            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(accessModel.getLogin(), requestID, request, data, LocalDateTime.now());
            auditoryProducer.sendAuditory(rabbitMQDTO);
        } catch (Exception ex) {
            logger.warn("Failed to send audit: {}", ex.getMessage());
        }
    }
}
