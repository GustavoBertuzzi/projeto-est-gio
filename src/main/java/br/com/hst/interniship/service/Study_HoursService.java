package br.com.hst.interniship.service;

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

    public List<Study_HoursModel> findAll() {
        return study_hoursRepository.findAll();
    }

    public Optional<Study_HoursModel> findById(Long id) {
        return study_hoursRepository.findById(id);
    }

    public Study_HoursModel save(Study_HoursModel study_hours) {
        return study_hoursRepository.save(study_hours);
    }

    public void deleteById(Long id) {
        study_hoursRepository.deleteById(id);
    }

    public Study_HoursModel update(Long id, Study_HoursModel dadosAtualizados){
        return study_hoursRepository.findById(id).map(study_hoursModel -> {
            study_hoursModel.setHours(dadosAtualizados.getHours());
            study_hoursModel.setDt_last_update(dadosAtualizados.getDt_last_update());

            return study_hoursRepository.save(study_hoursModel);
        }).orElseThrow(() -> new RuntimeException("Registro de estudo não encontrado"));
    }

}
