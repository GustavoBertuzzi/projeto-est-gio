package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.Study_HoursModel;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class Study_HoursService {

    @Autowired
    private Study_HoursRepository study_hoursRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PersonRepository personRepository;

    public List<Study_HoursModel> findAll() {
        return study_hoursRepository.findAll();
    }

    public List<Study_HoursModel> findByPerson(PersonModel person) { return study_hoursRepository.findByPerson(person); }

    public BaseResponse addHours(String document, String materialCode, Double hours) {
        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus());
        }

        Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
        if (materialOpt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.MATERIAL_NotFound.getCode(),
                    OperationCode.MATERIAL_NotFound.getDescription(),
                    null,
                    OperationCode.MATERIAL_NotFound.getHttpStatus());
        }

        Study_HoursModel studyhours = new Study_HoursModel();
        studyhours.setPerson(personOpt.get());
        studyhours.setMaterial(materialOpt.get());
        studyhours.setHours(hours);
        Study_HoursModel saved = study_hoursRepository.save(studyhours);

        return new BaseResponse(null,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                saved,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    public BaseResponse deleteByDocumentAndCode(String document, String materialCode) {
        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus());
        }

        if (materialCode == null || materialCode.isBlank()) {
            return deleteAllByDocument(document);
        }

        Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
        if (materialOpt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.MATERIAL_NotFound.getCode(),
                    OperationCode.MATERIAL_NotFound.getDescription(),
                    null,
                    OperationCode.MATERIAL_NotFound.getHttpStatus());
        }

        List<Study_HoursModel> hours = study_hoursRepository.findByPersonAndMaterial(personOpt.get(), materialOpt.get());
        if (hours.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.HOURS_StillRelated.getCode(),
                    "Nenhuma hora encontrada para essa pessoa e material.",
                    null,
                    OperationCode.HOURS_StillRelated.getHttpStatus());
        }

        study_hoursRepository.deleteAll(hours);

        return new BaseResponse(null,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Horas deletadas com sucesso para o material informado.",
                null,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    public BaseResponse deleteAllByDocument(String document) {
        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus());
        }

        List<Study_HoursModel> hours = study_hoursRepository.findByPerson(personOpt.get());
        if (hours.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.HOURS_StillRelated.getCode(),
                    "Nenhuma hora encontrada para essa pessoa.",
                    null,
                    OperationCode.HOURS_StillRelated.getHttpStatus());
        }

        study_hoursRepository.deleteAll(hours);

        return new BaseResponse(null,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Todas as horas dessa pessoa foram deletadas.",
                null,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    public BaseResponse deleteSpecificHours(String document, String materialCode, Double hoursToDelete) {
        if (hoursToDelete == null || hoursToDelete <= 0) {
            return new BaseResponse(null,
                    OperationCode.INVALID_RequestValue.getCode(),
                    "A quantidade de horas a deletar deve ser maior que zero.",
                    null,
                    OperationCode.INVALID_RequestValue.getHttpStatus());
        }

        Optional<PersonModel> personOpt = personRepository.findByDocument(document);
        if (personOpt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.PERSON_NotFound.getCode(),
                    OperationCode.PERSON_NotFound.getDescription(),
                    null,
                    OperationCode.PERSON_NotFound.getHttpStatus());
        }

        Optional<MaterialModel> materialOpt = materialRepository.findByMaterialCode(materialCode);
        if (materialOpt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.MATERIAL_NotFound.getCode(),
                    OperationCode.MATERIAL_NotFound.getDescription(),
                    null,
                    OperationCode.MATERIAL_NotFound.getHttpStatus());
        }

        List<Study_HoursModel> registros = study_hoursRepository.findByPersonAndMaterial(personOpt.get(), materialOpt.get());
        if (registros.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.HOURS_StillRelated.getCode(),
                    "Nenhum registro encontrado para essa pessoa e material.",
                    null,
                    OperationCode.HOURS_StillRelated.getHttpStatus());
        }

        for (Study_HoursModel registro : registros) {
            double horasAtuais = registro.getHours();
            double novaQuantidade = horasAtuais - hoursToDelete;

            if (novaQuantidade <= 0) {
                study_hoursRepository.delete(registro);
            } else {
                registro.setHours(novaQuantidade);
                study_hoursRepository.save(registro);
            }
        }

        return new BaseResponse(null,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Horas específicas removidas com sucesso.",
                null,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    public BaseResponse update(Long id, Study_HoursModel dadosAtualizados) {
        Optional<Study_HoursModel> opt = study_hoursRepository.findById(id);
        if (opt.isEmpty()) {
            return new BaseResponse(null,
                    OperationCode.HOURS_StillRelated.getCode(),
                    "Registro de estudo não encontrado.",
                    null,
                    OperationCode.HOURS_StillRelated.getHttpStatus());
        }

        Study_HoursModel entity = opt.get();
        entity.setHours(dadosAtualizados.getHours());
        entity.setDt_last_update(dadosAtualizados.getDt_last_update());
        Study_HoursModel saved = study_hoursRepository.save(entity);

        return new BaseResponse(null,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                "Registro atualizado com sucesso.",
                saved,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }

    public BaseResponse save(@Valid Study_HoursModel studyHoursModel) {
        Study_HoursModel saved = study_hoursRepository.save(studyHoursModel);
        return new BaseResponse(null,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                saved,
                OperationCode.SUCCESSFUL_Operation.getHttpStatus());
    }
}
