package br.com.hst.interniship.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialGetRequestDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialRequestDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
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
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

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

    public MaterialService(PersonRepository personRepository, MaterialRepository materialRepository, Study_HoursRepository studyHoursRepository, AuditoryProducer auditoryProducer) {
    }


    public BaseResponse insertMaterial(MaterialRequestDTO materialRequestDTO) {

        Optional<PersonModel> personOptional = personRepository.findByDocument(materialRequestDTO.person().document());

        if (personOptional.isEmpty()) {
            return new BaseResponse(
                    materialRequestDTO.requestID(),
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
        }


        Long idPerson = personOptional.get().getIdPerson();

        if (materialRepository.existsByMaterialCodeAndIdPerson(materialRequestDTO.material().materialCode(), idPerson)) {
            return new BaseResponse(
                    materialRequestDTO.requestID(),
                    OperationCode.MATERIAL_StillRelated.getCode(),
                    OperationCode.MATERIAL_StillRelated.getDescription(),
                    null,
                    OperationCode.MATERIAL_StillRelated.getHttpStatus()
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
                materialRequestDTO.requestID(),
                materialDTO,
                saved,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            log.warn("Enviando mensagem com sucesso de Inserção de Material para RabbitMQ");
        } catch (Exception ex) {
            log.warn("Falha ao enviar mensagem de Inserção de Material para RabbitMQ: {}", ex.getMessage());
        }


        return new BaseResponse(materialRequestDTO.requestID(), OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(), null, OperationCode.SUCCESSFUL_Operation.getHttpStatus());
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


    public List<MaterialModel> findByDocumentAndMaterialCode(MaterialGetRequestDTO getDTO) {
        PersonModel person = personRepository.findByDocument(getDTO.person().document())
                .orElse(null);

        if (person == null) {
            return Collections.emptyList();
        }

        Optional<MaterialModel> material = materialRepository
                .findByDocumentAndMaterialCode(person.getDocument(), getDTO.materialCode().materialCode());

        return material.map(List::of).orElse(Collections.emptyList());
    }




    public BaseResponse deleteMaterial(MaterialDeleteDTO deleteDTO) {

        /*if (deleteDTO.person() == null || deleteDTO.person().document() == null || deleteDTO.person().document().isBlank()) {
            return new BaseResponse(
                    deleteDTO.requestID(),
                    OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                    OperationCode.ARGUMENT_NullOrEmpty.getDescription() + ": Documento não pode ser nulo ou vazio",
                    null,
                    OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
            );
        }*/

        if (deleteDTO.materialCode() != null && deleteDTO.materialCode().materialCode() != null
                && deleteDTO.materialCode().materialCode().length() > 3) {
            return new BaseResponse(
                    deleteDTO.requestID(),
                    OperationCode.VARIABLE_MAX_CHARACTER.getCode(),
                    OperationCode.VARIABLE_MAX_CHARACTER.getDescription(),
                    null,
                    OperationCode.VARIABLE_MAX_CHARACTER.getHttpStatus()
            );
        }

        //Verifica a validade do docmunto
        PersonModel personModel = personRepository.findByDocument(deleteDTO.person().document()).orElse(null);
        if (personModel == null) {
            return new BaseResponse(
                    deleteDTO.requestID(),
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
        }

        // Exclusão via DOCUMENT
        if (deleteDTO.materialCode().materialCode() == null || deleteDTO.materialCode().materialCode().isEmpty() || deleteDTO.materialCode().materialCode().isBlank()) {

            List<MaterialModel> materiais = materialRepository.findByIdPerson(personModel.getIdPerson());

            // Verifica se existe alguma hora lançada para qualquer material dessa pessoa
            BaseResponse hoursStillList = validateStudyHoursList(deleteDTO.requestID(), materiais);
            if (hoursStillList != null) {return hoursStillList;}

            materialRepository.deleteAll(materiais);

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();

            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                    accessModel.getLogin(),
                    deleteDTO.requestID(),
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
                    deleteDTO.requestID(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription() + "\"Todos os materiais do documento informado foram removidos com sucesso\"",
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
        } else {
            //EXCLUSÃO VIA DOCUMENT & MATERIALCODE
            MaterialModel material = materialRepository.findByIdPersonAndMaterialCode(personModel.getIdPerson(), deleteDTO.materialCode().materialCode()).orElse(null);
            if (material == null) {
                return new BaseResponse(
                        deleteDTO.requestID(),
                        OperationCode.MATERIAL_NotFound.getCode(),
                        OperationCode.MATERIAL_NotFound.getDescription(),
                        null,
                        OperationCode.MATERIAL_NotFound.getHttpStatus()
                );
            }

            BaseResponse hoursStill = validateStudyHours(deleteDTO.requestID(), material);
            if (hoursStill != null) {return hoursStill;}

            materialRepository.delete(material);

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            AccessModel accessModel = (AccessModel) authentication.getPrincipal();

            RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                    accessModel.getLogin(),
                    deleteDTO.requestID(),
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
                    deleteDTO.requestID(),
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    OperationCode.SUCCESSFUL_Operation.getDescription() + "Material removido com sucesso",
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
        }
    }




    public BaseResponse updateMaterial(String document, MaterialRequestDTO materialDTOUpdated) {
        if (!personRepository.existsByDocument(document)) {
            return new BaseResponse(
                    materialDTOUpdated.requestID(),
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
        }

        BaseResponse baseResponse = new BaseResponse(
                materialDTOUpdated.requestID(),
                OperationCode.MATERIAL_NotFound.getCode(),
                OperationCode.MATERIAL_NotFound.getDescription(),
                null,
                OperationCode.MATERIAL_NotFound.getHttpStatus()
        );

        Long idPerson = personRepository.findByDocument(document).orElseThrow().getIdPerson();

        MaterialModel materialModel = materialRepository.findByIdPersonAndMaterialCode(
                idPerson, materialDTOUpdated.material().materialCode()).orElse(null);

        if (materialModel == null) {return baseResponse;}

        if (materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(
                materialDTOUpdated.material().materialCode(), idPerson, materialModel.getIdMaterial())) {
            return new BaseResponse(
                    materialDTOUpdated.requestID(),
                    OperationCode.MATERIAL_AlreadyExists.getCode(),
                    OperationCode.MATERIAL_AlreadyExists.getDescription(),
                    null,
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
                materialDTOUpdated.requestID(),
                updatedMaterialModel,
                updatedMaterialModel,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            log.warn("Enviando mensagem com sucesso de Atualização de Material para RabbitMQ");
        } catch (Exception ex) {
            log.warn("Falha ao enviar mensagem de Atualização de Material para RabbitMQ: {}", ex.getMessage());
        }

        return new BaseResponse(
                materialDTOUpdated.requestID(),
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                null,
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handlerException(MethodArgumentNotValidException ex) {
        String idRequest = null;
        if (ex.getBindingResult().getTarget() instanceof MaterialDeleteDTO materialRequestDTO) {
            idRequest = materialRequestDTO.requestID();
        }

        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .sorted(Comparator
                        .comparing(FieldError::getField)
                        .thenComparing(FieldError::getCode)
                        .thenComparing(FieldError::getDefaultMessage))
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; " + System.lineSeparator()));

        if (errorMessage.isEmpty()) {
            errorMessage ="Erro de validação no modelo";
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse(
                        idRequest,
                        OperationCode.ARGUMENT_NullOrEmpty.getCode(),
                        errorMessage,
                        null,
                        OperationCode.ARGUMENT_NullOrEmpty.getHttpStatus()
                ));
    }

}

