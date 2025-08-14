package br.com.hst.interniship.service;

import java.util.List;
import java.util.Optional;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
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

    public List<MaterialModel> findAll() {
        return materialRepository.findAll();
    }


    public void deleteMaterial(String document, String materialCode) {

        // EXCLUSÃO VIA DOCUMENT
        if (document != null && !document.isBlank() &&
                (materialCode == null || materialCode.isBlank())) {

            PersonModel personModel = personRepository.findByDocument(document)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));

            List<MaterialModel> materiais = materialRepository.findByIdPerson(personModel.getIdPerson());

            for (MaterialModel material : materiais) {
                if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Existem horas lançadas para o material " + material.getMaterialCode());
                }
            }
            materialRepository.deleteAll(materiais);
            return;
        }

        // EXCLUSÃO VIA MATERIALCODE
        if ((document == null || document.isBlank()) &&
                (materialCode != null && !materialCode.isBlank())) {

            MaterialModel material = materialRepository.findByMaterialCode(materialCode)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Material não encontrado"));

            if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Não é possível excluir um material com horas lançadas");
            }
            materialRepository.delete(material);
            return;
        }

        // EXCLUSÃO VIA DOCUMENT & MATERIALCODE
        if (document != null && !document.isBlank() &&
                materialCode != null && !materialCode.isBlank()) {

            PersonModel personModel = personRepository.findByDocument(document)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));

            MaterialModel material = materialRepository.findByIdPersonAndMaterialCode(personModel.getIdPerson(), materialCode)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Material não encontrado"));

            if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Não é possível excluir material com horas lançadas");
            }
            materialRepository.delete(material);
            return;
        }

        // REQUISIÇÃO INVÁLIDA
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "É necessário informar pelo menos 'document' ou 'materialCode'");
    }



    public MaterialDTO save(MaterialDTO materialDTO) {
        if (materialRepository.existsByMaterialCodeAndIdPerson(materialDTO.materialCode(), materialDTO.idPerson())) {
            throw new IllegalStateException("Material já existente");
        }
        MaterialModel entity = convertToEntity(materialDTO);
        MaterialModel saved = materialRepository.save(entity);
        return convertToDTO(saved);
    }


    public List<MaterialModel> findByDocument(String document) {
        return materialRepository.findByPersonDocument(document);
    }


    public List<MaterialDTO> findByDocumentAndMaterialCode(String document, String materialCode) {
        return materialRepository.findByDocumentAndMaterialCode(document, materialCode).stream()
                .map(this::convertToDTO).toList();
    }


    public MaterialDTO update(Long idMaterial, MaterialDTO materialDTOUpdated) {
        MaterialModel materialModel = materialRepository.findById(idMaterial).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Material com id " + idMaterial + " não encontrado."
        ));

        if (materialRepository.existsByMaterialCodeAndIdPerson(materialDTOUpdated.materialCode(), materialDTOUpdated.idPerson())
                && !materialModel.getIdMaterial().equals(idMaterial)) {
            throw new IllegalStateException("Já existe um material com esse código para essa pessoa");
        }

        if (materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(
                materialDTOUpdated.materialCode(),
                materialDTOUpdated.idPerson(),
                idMaterial
        )) {
            throw new IllegalStateException("Já existe um material com esse código para essa pessoa");
        }

        materialModel.setMaterialName(materialDTOUpdated.materialName());
        materialModel.setMaterialCode(materialDTOUpdated.materialCode());
        materialModel.setSource(materialDTOUpdated.source());

        MaterialModel updatedMaterialModel = materialRepository.save(materialModel);
        return convertToDTO(updatedMaterialModel);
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

