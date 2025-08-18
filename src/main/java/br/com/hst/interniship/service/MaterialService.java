package br.com.hst.interniship.service;

import java.util.List;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MaterialService {

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private Study_HoursRepository studyHoursRepository;

    @Autowired
    private PersonRepository personRepository;

    // DELETE MATERIAL
    public void deleteMaterial(String document, String materialCode) {

        // Exclusão via DOCUMENT
        if (document != null && !document.isBlank() && (materialCode == null || materialCode.isBlank())) {

            PersonModel person = personRepository.findByDocument(document)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));

            List<MaterialModel> materiais = materialRepository.findByIdPerson((Long) person.getIdPerson());

            for (MaterialModel material : materiais) {
                if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Existem horas lançadas para o material " + material.getMaterialCode());
                }
            }

            materialRepository.deleteAll(materiais);
            return;
        }

        // Exclusão via MATERIALCODE
        if ((document == null || document.isBlank()) && (materialCode != null && !materialCode.isBlank())) {

            MaterialModel material = materialRepository.findByMaterialCode(materialCode)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Material não encontrado"));

            if (studyHoursRepository.existsByMaterial_IdMaterial(material.getIdMaterial())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Não é possível excluir um material com horas lançadas");
            }

            materialRepository.delete(material);
            return;
        }

        // Requisição inválida
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "É necessário informar pelo menos 'document' ou 'materialCode'");
    }

    // SAVE MATERIAL
    public BaseResponse save(MaterialDTO materialDTO) {
        if (materialRepository.existsByMaterialCodeAndIdPerson(materialDTO.materialCode(), materialDTO.idPerson())) {
            return new BaseResponse(null, OperationCode.MATERIAL_AlreadyExists.getCode(),
                    OperationCode.MATERIAL_AlreadyExists.getDescription(), null, null);
        }

        MaterialModel entity = convertToEntity(materialDTO);
        MaterialModel saved = materialRepository.save(entity);

        return new BaseResponse(null, OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(), saved, null);
    }

    // FIND MATERIALS
    public List<MaterialModel> findByDocument(String document) {
        return materialRepository.findByPersonDocument(document);
    }

    public List<MaterialModel> findAll() {
        return materialRepository.findAll();
    }

    public List<MaterialDTO> findByDocumentAndMaterialCode(String document, String materialCode) {
        return materialRepository.findByDocumentAndMaterialCode(document, materialCode).stream()
                .map(this::convertToDTO).toList();
    }

    // UPDATE MATERIAL
    public MaterialDTO update(Long idMaterial, MaterialDTO materialDTOUpdated) {
        MaterialModel material = materialRepository.findById(idMaterial)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Material com id " + idMaterial + " não encontrado."));

        if (materialRepository.existsByMaterialCodeAndIdPersonAndIdMaterialNot(
                materialDTOUpdated.materialCode(), materialDTOUpdated.idPerson(), idMaterial)) {
            throw new IllegalStateException("Já existe um material com esse código para essa pessoa");
        }

        material.setMaterialName(materialDTOUpdated.materialName());
        material.setMaterialCode(materialDTOUpdated.materialCode());
        material.setSource(materialDTOUpdated.source());

        MaterialModel updated = materialRepository.save(material);
        return convertToDTO(updated);
    }

    // DTO ↔ ENTITY CONVERSIONS
    private MaterialModel convertToEntity(MaterialDTO dto) {
        return new MaterialModel(dto.idMaterial(), dto.idPerson(), dto.materialCode(),
                dto.materialName(), dto.source(), dto.dtStart(), dto.dtEnd());
    }

    private MaterialDTO convertToDTO(MaterialModel model) {
        return new MaterialDTO(model.getIdMaterial(), model.getIdPerson(), model.getMaterialCode(),
                model.getMaterialName(), model.getSource(), model.getDtStart(), model.getDtEnd());
    }
}
