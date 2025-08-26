package br.com.hst.interniship.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialRequestDTO;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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


    //Enxutar DeleteMaterial
    public BaseResponse deleteMaterial(String document, String materialCode, String requestId) {

        //Verifica a validade do docmunto
        if ((document == null || document.isBlank())) {
            return new BaseResponse(
                    requestId,
                    OperationCode.INVALID_RequestValue.getCode(),
                    OperationCode.INVALID_RequestValue.getDescription(),
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus()
            );
        }

        PersonModel personModel = personRepository.findByDocument(document).orElse(null);
        if (personModel == null) {
            return new BaseResponse(
                    requestId,
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus()
            );
        }

        // Exclusão via DOCUMENT
        if (materialCode == null || materialCode.isBlank()) {

            List<MaterialModel> materiais = materialRepository.findByIdPerson(personModel.getIdPerson());

            // Verifica se existe alguma hora lançada para qualquer material dessa pessoa
            BaseResponse hoursStillList = validateStudyHoursList(requestId, materiais);
            if (hoursStillList != null) {return hoursStillList;}

            materialRepository.deleteAll(materiais);
            return new BaseResponse(
                    requestId,
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    "Todos os materiais do documento informado foram removidos com sucesso",
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
        } else {
            //EXCLUSÃO VIA DOCUMENT & MATERIALCODE
            MaterialModel material = materialRepository.findByIdPersonAndMaterialCode(personModel.getIdPerson(), materialCode).orElse(null);
            if (material == null) {
                return new BaseResponse(
                        requestId,
                        OperationCode.MATERIAL_NotFound.getCode(),
                        OperationCode.MATERIAL_NotFound.getDescription(),
                        null,
                        OperationCode.MATERIAL_NotFound.getHttpStatus()
                );
            }

            BaseResponse hoursStill = validateStudyHours(requestId, material);
            if (hoursStill != null) {return hoursStill;}

            materialRepository.delete(material);
            return new BaseResponse(
                    requestId,
                    OperationCode.SUCCESSFUL_Operation.getCode(),
                    "Material removido com sucesso",
                    null,
                    OperationCode.SUCCESSFUL_Operation.getHttpStatus()
            );
        }
    }





    public BaseResponse save(MaterialDTO materialDTO) {
        BaseResponse baseResponse = new BaseResponse(null, OperationCode.MATERIAL_AlreadyExists.getCode(),
                OperationCode.MATERIAL_AlreadyExists.getDescription(), null, null);

        if (materialRepository.existsByMaterialCodeAndIdPerson(materialDTO.materialCode(), materialDTO.idPerson())) {
            return baseResponse;
        }
        MaterialModel entity = convertToEntity(materialDTO);
        MaterialModel saved = materialRepository.save(entity);
        baseResponse = new BaseResponse(null, OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(), saved, null);
        return baseResponse;
    }



    public List<MaterialModel> findByDocument(String document) {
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

        List<MaterialModel> materials = new ArrayList<>();
        optionalMaterial.ifPresent(materials::add);
        return materials;
    }



    public BaseResponse update(String document, MaterialRequestDTO materialDTOUpdated) {
        BaseResponse baseResponse = new BaseResponse(
                null,
                OperationCode.MATERIAL_NotFound.getCode(),
                OperationCode.MATERIAL_NotFound.getDescription(),
                null,
                OperationCode.MATERIAL_NotFound.getHttpStatus()
        );
        Long idPerson = personRepository.findByDocument(document)
                .orElseThrow(() -> new ResponseStatusException(
                        OperationCode.PERSON_NotFound.getHttpStatus(),
                        OperationCode.PERSON_NotFound.getDescription()
                )).getIdPerson();


        MaterialModel materialModel = materialRepository.findByIdPersonAndMaterialCode(
                idPerson, materialDTOUpdated.material().materialCode())
                .orElse(null);


        if (materialModel == null) {return baseResponse;}

        if (materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(
                materialDTOUpdated.material().materialCode(), idPerson,
                materialModel.getIdMaterial())) {
            return new BaseResponse(
                    null,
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

        return new BaseResponse(
                null,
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

