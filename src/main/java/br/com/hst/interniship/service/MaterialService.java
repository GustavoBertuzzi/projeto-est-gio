package br.com.hst.interniship.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.*;
import br.com.hst.interniship.model.dto.materialDTO.*;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class MaterialService {

    @Autowired
    private MaterialRepository materialRepository;
    @Autowired
    private Study_HoursRepository studyHoursRepository;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private AuditoryProducer auditoryProducer;

    private static final Logger log = LoggerFactory.getLogger(MaterialService.class);
    private Study_HoursModel model;

    public MaterialService(PersonRepository personRepository, MaterialRepository materialRepository,
                           Study_HoursRepository studyHoursRepository, AuditoryProducer auditoryProducer) {
    }

    public BaseResponse insertMaterial(MaterialRequestDTO materialRequestDTO) {
        Optional<PersonModel> personOptional = personRepository.findByDocument(materialRequestDTO.person().document());
        if (personOptional.isEmpty())
            return ResponseFactory.error(materialRequestDTO.requestID(), OperationCode.PERSON_NotFound);

        Long idPerson = personOptional.get().getIdPerson();

        if (materialRepository.existsByMaterialCodeAndIdPerson(materialRequestDTO.material().materialCode(), idPerson))
            return ResponseFactory.error(materialRequestDTO.requestID(), OperationCode.MATERIAL_StillRelated);

        MaterialDTO materialDTO = new MaterialDTO(
                null,
                idPerson,
                materialRequestDTO.material().materialCode(),
                materialRequestDTO.material().materialName(),
                materialRequestDTO.material().source(),
                LocalDate.now(),
                null
        );

        MaterialModel entity = convertToEntity(materialDTO);
        MaterialModel saved = materialRepository.save(entity);

        sendRabbit(materialRequestDTO.requestID(), materialDTO, saved, "Material Insertion");

        return ResponseFactory.success(materialRequestDTO.requestID(),
                OperationCode.SUCCESSFUL_Operation.getDescription(), model);
    }

    public List<MaterialModel> findByDocument(String document) {
        if (!personRepository.existsByDocument(document))
            return Collections.emptyList();

        return materialRepository.findByPersonDocument(document);
    }

    public List<MaterialModel> findAll(@Valid MaterialGetRequestDTO dto) {
        return materialRepository.findAll();
    }

    public List<MaterialModel> findByDocumentAndMaterialCode(MaterialGetRequestDTO getDTO) {
        PersonModel person = personRepository.findByDocument(getDTO.person().document()).orElse(null);
        if (person == null)
            return Collections.emptyList();

        Optional<MaterialModel> material = materialRepository
                .findByDocumentAndMaterialCode(person.getDocument(), getDTO.materialCode().materialCode());

        return material.map(List::of).orElse(Collections.emptyList());
    }

    public BaseResponse deleteMaterial(MaterialDeleteDTO deleteDTO) {
        if (deleteDTO.materialCode() != null &&
                deleteDTO.materialCode().materialCode() != null &&
                deleteDTO.materialCode().materialCode().length() > 3)
            return ResponseFactory.error(deleteDTO.requestID(), OperationCode.VARIABLE_MAX_CHARACTER);

        PersonModel personModel = personRepository.findByDocument(deleteDTO.person().document()).orElse(null);
        if (personModel == null)
            return ResponseFactory.error(deleteDTO.requestID(), OperationCode.PERSON_NotFound);

        if (deleteDTO.materialCode() == null ||
                deleteDTO.materialCode().materialCode() == null ||
                deleteDTO.materialCode().materialCode().isBlank()) {

            List<MaterialModel> materials = materialRepository.findByIdPerson(personModel.getIdPerson());
            BaseResponse hoursStillList = validateStudyHoursList(deleteDTO.requestID(), materials);
            if (hoursStillList != null)
                return hoursStillList;

            materialRepository.deleteAll(materials);
            sendRabbit(deleteDTO.requestID(), materials, deleteDTO, "Material Deletion (via Document)");
            return ResponseFactory.success(deleteDTO.requestID(),
                    "All materials for the given document were successfully removed", model);
        }

        MaterialModel material = materialRepository
                .findByIdPersonAndMaterialCode(personModel.getIdPerson(), deleteDTO.materialCode().materialCode())
                .orElse(null);

        if (material == null)
            return ResponseFactory.error(deleteDTO.requestID(), OperationCode.MATERIAL_NotFound);

        BaseResponse hoursStill = validateStudyHours(deleteDTO.requestID(), material);
        if (hoursStill != null)
            return hoursStill;

        materialRepository.delete(material);
        sendRabbit(deleteDTO.requestID(), material, deleteDTO, "Material Deletion (via Document + MaterialCode)");

        return ResponseFactory.success(deleteDTO.requestID(), "Material successfully removed", model);
    }

    public BaseResponse updateMaterial(String document, MaterialRequestDTO materialDTOUpdated) {
        if (!personRepository.existsByDocument(document))
            return ResponseFactory.error(materialDTOUpdated.requestID(), OperationCode.PERSON_NotFound);

        Long idPerson = personRepository.findByDocument(document).orElseThrow().getIdPerson();

        MaterialModel materialModel = materialRepository
                .findByIdPersonAndMaterialCode(idPerson, materialDTOUpdated.material().materialCode())
                .orElse(null);

        if (materialModel == null)
            return ResponseFactory.error(materialDTOUpdated.requestID(), OperationCode.MATERIAL_NotFound);

        if (materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(
                materialDTOUpdated.material().materialCode(), idPerson, materialModel.getIdMaterial()))
            return ResponseFactory.error(materialDTOUpdated.requestID(), OperationCode.MATERIAL_AlreadyExists);

        materialModel.setMaterialName(materialDTOUpdated.material().materialName());
        materialModel.setMaterialCode(materialDTOUpdated.material().materialCode());
        materialModel.setSource(materialDTOUpdated.material().source());
        materialModel.setDtEnd(LocalDate.now());

        MaterialModel updated = materialRepository.save(materialModel);
        sendRabbit(materialDTOUpdated.requestID(), updated, updated, "Material Update");

        return ResponseFactory.success(materialDTOUpdated.requestID(), "Material successfully updated", model);
    }

    private void sendRabbit(String requestID, Object before, Object after, String operation) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();
            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(accessModel.getLogin(), requestID, before, after, LocalDateTime.now());
            auditoryProducer.sendAuditory(rabbitMQDTO);
            log.warn("Successfully sent {} message to RabbitMQ", operation);
        } catch (Exception ex) {
            log.warn("Failed to send {} message to RabbitMQ: {}", operation, ex.getMessage());
        }
    }

    private BaseResponse validateStudyHoursList(String requestId, List<MaterialModel> materials) {
        for (MaterialModel material : materials)
            if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial()))
                return ResponseFactory.error(requestId, OperationCode.HOURS_StillRelated);

        return null;
    }

    private BaseResponse validateStudyHours(String requestId, MaterialModel material) {
        if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial()))
            return ResponseFactory.error(requestId, OperationCode.HOURS_StillRelated);
        return null;
    }

    private MaterialModel convertToEntity(MaterialDTO materialDTO) {
        return new MaterialModel(
                materialDTO.idMaterial(),
                materialDTO.idPerson(),
                materialDTO.materialCode(),
                materialDTO.materialName(),
                materialDTO.source(),
                materialDTO.dtStart(),
                materialDTO.dtEnd()
        );
    }

    private MaterialDTO convertToDTO(MaterialModel materialModel) {
        return new MaterialDTO(
                materialModel.getIdMaterial(),
                materialModel.getIdPerson(),
                materialModel.getMaterialCode(),
                materialModel.getMaterialName(),
                materialModel.getSource(),
                materialModel.getDtStart(),
                materialModel.getDtEnd()
        );
    }
}
