package br.com.hst.interniship.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.controller.MaterialController;
import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialRequestDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Null;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.repository.MaterialRepository;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MaterialService {

    @Autowired
    MaterialRepository materialRepository;
    @Autowired
    Study_HoursRepository studyHoursRepository;
    @Autowired
    PersonRepository personRepository;
    @Autowired
    AuditoryProducer auditoryProducer;

    private static final Logger log = LoggerFactory.getLogger(MaterialService.class);



    public BaseResponse save(MaterialRequestDTO materialRequestDTO) {
        //iNicia com um baseResponse base (assumindo que o material já existe)
        PersonModel person = personRepository.findByDocument(materialRequestDTO.person().document()).orElse(null);
        if (person == null) {
            return new BaseResponse(
                    materialRequestDTO.requestId(),
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    materialRequestDTO.person().document(),
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
        }

        PersonModel personModel = personRepository.findByDocument(materialRequestDTO.person().document()).orElseThrow();
        Long idPerson = personModel.getIdPerson();

        if (materialRepository.existsByMaterialCodeAndIdPerson(materialRequestDTO.material().materialCode(), idPerson)) {
            return new BaseResponse(
                    materialRequestDTO.requestId(),
                    OperationCode.MATERIAL_StillRelated.getCode(),
                    OperationCode.MATERIAL_StillRelated.getDescription(),
                    materialRequestDTO,
                    OperationCode.MATERIAL_AlreadyExists.getHttpStatus()
            );
        }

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

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccessModel accessModel = (AccessModel) authentication.getPrincipal();

        RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                accessModel.getLogin(),
                materialRequestDTO.requestId(),
                materialDTO,
                materialRequestDTO,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            log.warn("Enviando mensagem com sucesso de Inserção de Material para RabbitMQ");
        } catch (Exception ex) {
            log.warn("Falha ao enviar mensagem de Inserção de Material para RabbitMQ: {}", ex.getMessage());
        }


        return new BaseResponse(materialRequestDTO.requestId(), OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(), saved, OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }


    public List<MaterialModel> findByDocument(String document) {
        if (!personRepository.existsByDocument(document)) {
            return Collections.emptyList();
        }

        return materialRepository.findByPersonDocument(document);
    }

    public List<MaterialModel> findAll() {
        return materialRepository.findAll();
    }


    public List<MaterialModel> findByDocumentAndMaterialCode(String document, String materialCode) {
        PersonModel person = personRepository.findByDocument(document)
                .orElseThrow(() -> new RuntimeException("Pessoa não encontrada para documento: " + document));

        Optional<MaterialModel> optionalMaterial = materialRepository.findByIdPersonAndMaterialCode(
                person.getIdPerson(), materialCode
        );
        return optionalMaterial.map(List::of).orElseGet(Collections::emptyList);
    }


    public BaseResponse deleteMaterial(MaterialRequestDTO deleteDTO) {

        //Verifica a validade do docmunto
        PersonModel personModel = personRepository.findByDocument(deleteDTO.person().document()).orElse(null);
        if (personModel == null) {
            return new BaseResponse(
                    deleteDTO.requestId(),
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
        }

        // Exclusão via DOCUMENT
        if (deleteDTO.material().materialCode() == null || deleteDTO.material().materialCode().isBlank()) {

            List<MaterialModel> materiais = materialRepository.findByIdPerson(personModel.getIdPerson());

            // Verifica se existe alguma hora lançada para qualquer material dessa pessoa
            BaseResponse hoursStillList = validateStudyHoursList(deleteDTO.requestId(), materiais);
            if (hoursStillList != null) {return hoursStillList;}

            materialRepository.deleteAll(materiais);

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();

            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                    accessModel.getLogin(),
                    deleteDTO.requestId(),
                    materiais,
                    deleteDTO,
                    LocalDateTime.now()
            );

            try {
                auditoryProducer.sendAuditory(rabbitMQDTO);
                log.warn("Enviando mensagem com sucesso de Exclusão de Material (via Document) para RabbitMQ");
            } catch (Exception ex) {
                log.warn("Falha ao enviar mensagem de Exclusão de Material (via Document) para RabbitMQ: {}", ex.getMessage());
            }

            return new BaseResponse(
                    deleteDTO.requestId(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription() + "\"Todos os materiais do documento informado foram removidos com sucesso\"",
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
        } else {
            //EXCLUSÃO VIA DOCUMENT & MATERIALCODE
            MaterialModel material = materialRepository.findByIdPersonAndMaterialCode(personModel.getIdPerson(), deleteDTO.material().materialCode()).orElse(null);
            if (material == null) {
                return new BaseResponse(
                        deleteDTO.requestId(),
                        OperationCode.MATERIAL_NotFound.getCode(),
                        OperationCode.MATERIAL_NotFound.getDescription(),
                        null,
                        OperationCode.MATERIAL_NotFound.getHttpStatus()
                );
            }

            BaseResponse hoursStill = validateStudyHours(deleteDTO.requestId(), material);
            if (hoursStill != null) {return hoursStill;}

            materialRepository.delete(material);

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();

            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                    accessModel.getLogin(),
                    deleteDTO.requestId(),
                    material,
                    deleteDTO,
                    LocalDateTime.now()
            );

            try {
                auditoryProducer.sendAuditory(rabbitMQDTO);
                log.warn("Enviando mensagem com sucesso de Exclusão de Material (via Document + MaterialCode) para RabbitMQ");
            } catch (Exception ex) {
                log.warn("Falha ao enviar mensagem de Exclusão de Material (via Document + MaterialCode) para RabbitMQ: {}", ex.getMessage());
            }

            return new BaseResponse(
                    deleteDTO.requestId(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription() + "Material removido com sucesso",
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
        }
    }




    public BaseResponse update(String document, MaterialRequestDTO materialDTOUpdated) {
        if (!personRepository.existsByDocument(document)) {
            return new BaseResponse(
                    materialDTOUpdated.requestId(),
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    materialDTOUpdated,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
        }

        BaseResponse baseResponse = new BaseResponse(
                materialDTOUpdated.requestId(),
                OperationCode.MATERIAL_NotFound.getCode(), OperationCode.MATERIAL_NotFound.getDescription(),
                materialDTOUpdated, OperationCode.MATERIAL_NotFound.getHttpStatus()
        );

        Long idPerson = personRepository.findByDocument(document).orElseThrow().getIdPerson();

        MaterialModel materialModel = materialRepository.findByIdPersonAndMaterialCode(
                idPerson, materialDTOUpdated.material().materialCode()).orElse(null);

        if (materialModel == null) {return baseResponse;}

        if (materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(
                materialDTOUpdated.material().materialCode(), idPerson, materialModel.getIdMaterial())) {
            return new BaseResponse(
                    materialDTOUpdated.requestId(),
                    OperationCode.MATERIAL_AlreadyExists.getCode(),
                    OperationCode.MATERIAL_AlreadyExists.getDescription(),
                    materialDTOUpdated,
                    OperationCode.MATERIAL_AlreadyExists.getHttpStatus()
            );
        }

        materialModel.setMaterialName(materialDTOUpdated.material().materialName());
        materialModel.setMaterialCode(materialDTOUpdated.material().materialCode());
        materialModel.setSource(materialDTOUpdated.material().source());
        materialModel.setDtEnd(LocalDate.now());
        MaterialModel updatedMaterialModel = materialRepository.save(materialModel);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccessModel accessModel = (AccessModel) authentication.getPrincipal();

        RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                accessModel.getLogin(),
                materialDTOUpdated.requestId(),
                updatedMaterialModel,
                materialDTOUpdated,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            log.warn("Enviando mensagem com sucesso de Atualização de Material para RabbitMQ");
        } catch (Exception ex) {
            log.warn("Falha ao enviar mensagem de Atualização de Material para RabbitMQ: {}", ex.getMessage());
        }

        return new BaseResponse(
                materialDTOUpdated.requestId(),
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                updatedMaterialModel,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus()
        );
    }


    private BaseResponse validateStudyHoursList(String requestId, List<MaterialModel> materiais) {
        for (MaterialModel material : materiais) {
            if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial())) {
                return new BaseResponse(
                        requestId,
                        OperationCode.HOURS_StillRelated.getCode(),
                        OperationCode.HOURS_StillRelated.getDescription(),
                        null,
                        OperationCode.HOURS_StillRelated.getHttpStatus()
                );
            }
        }
        return null;
    }

    private BaseResponse validateStudyHours(String requestId, MaterialModel material) {
        if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial())) {
            return new BaseResponse(
                    requestId,
                    OperationCode.HOURS_StillRelated.getCode(),
                    OperationCode.HOURS_StillRelated.getDescription(),
                    null,
                    OperationCode.HOURS_StillRelated.getHttpStatus()
            );
        }
        return null;
    }





    //PELO USO DE DTO's NO CRUD MATERIAL, NECESSITA DESTE CONVERSOR DE DTO PARA ENTIDADE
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

    //PELO USO DE DTO's NO CRUD MATERIAL, NECESSITA DESTE CONVERSOR DE ENTIDADE PARA DTO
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

