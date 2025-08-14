package br.com.hst.interniship.service;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import br.com.hst.interniship.model.Study_HoursModel;
import br.com.hst.interniship.repository.Study_HoursRepository;

import org.springframework.beans.factory.annotation.Autowired;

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

    public Optional<Study_HoursModel> findById(Long id) {
        return study_hoursRepository.findById(id);
    }

    public Study_HoursModel addHours(String document, String materialCode, Double hours) {
        PersonModel person = personRepository.findByDocument(document)
                .orElseThrow(() -> new RuntimeException("Pessoa não encontrada"));

        MaterialModel material = materialRepository.findByMaterialCode(materialCode)
                .orElseThrow(() -> new RuntimeException("Matéria não encontrada"));

        Study_HoursModel studyhours = new Study_HoursModel();
        studyhours.setPerson(person);
        studyhours.setMaterial(material);
        studyhours.setHours(hours);
        return study_hoursRepository.save(studyhours);
    }

    public void deleteByDocumentAndCode(String document, String materialCode) {
        PersonModel person = personRepository.findByDocument(document)
                .orElseThrow(() -> new RuntimeException("Pessoa não encontrada"));

        if(materialCode == null || materialCode.isBlank()){
            List<Study_HoursModel> hours = study_hoursRepository.findByPerson(person);
            study_hoursRepository.deleteAll(hours);
        }
        else{
            MaterialModel material = materialRepository.findByMaterialCode(materialCode)
                    .orElseThrow(() -> new RuntimeException("Material não encontrado"));

            List<Study_HoursModel> hours = study_hoursRepository.findByPersonAndMaterial(person, material);
            study_hoursRepository.deleteAll(hours);
        }
    }

    public Study_HoursModel update(Long id, Study_HoursModel dadosAtualizados){
        return study_hoursRepository.findById(id).map(study_hoursModel -> {
            study_hoursModel.setHours(dadosAtualizados.getHours());
            study_hoursModel.setDt_last_update(dadosAtualizados.getDt_last_update());

            return study_hoursRepository.save(study_hoursModel);
        }).orElseThrow(() -> new RuntimeException("Registro de estudo não encontrado"));
    }

    public Study_HoursModel save(@Valid Study_HoursModel studyHoursModel) {
        return null;
    }
}
