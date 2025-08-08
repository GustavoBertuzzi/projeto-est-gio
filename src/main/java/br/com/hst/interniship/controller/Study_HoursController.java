package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.dto.StudyHoursDTO;
import br.com.hst.interniship.model.dto.StudyHoursDeleteDTO;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.hst.interniship.model.Study_HoursModel;
import br.com.hst.interniship.service.Study_HoursService;

import java.util.List;

@RestController
@RequestMapping("/study")

public class Study_HoursController {

    private Study_HoursService study_HoursService;

    public Study_HoursController (Study_HoursService study_HoursService){
        this.study_HoursService = study_HoursService;
    }

    //Salvar Horas de Estudo  (/study/launch)
    @PostMapping("/launch")
    public ResponseEntity<Study_HoursModel> launch(@RequestBody @Valid StudyHoursDTO studyHoursDTO) {
        Study_HoursModel created = study_HoursService.addHours(
                studyHoursDTO.document(),
                studyHoursDTO.materialCode(),
                studyHoursDTO.hours()
        );
        return ResponseEntity.ok(created);
    }

    //Apagar Horas de Estudo  (/study/delete)
    /*Validar se o código do material e o documento da pessoa já existem na base e se já estão relacionados
		- Se receber apenas o document, apagar todos as horas daquela pessoa*/
    @DeleteMapping("/delete")
    public ResponseEntity<Study_HoursModel> delete(@RequestBody @Valid StudyHoursDeleteDTO studyHoursDeleteDTO) {
        study_HoursService.deleteByDocumentAndCode(studyHoursDeleteDTO.document(), studyHoursDeleteDTO.materialCode());
        return ResponseEntity.noContent().build();
    }

    //Trazer Material estudado (/study/get)
    @GetMapping("/get")
    public ResponseEntity<List<Study_HoursModel>> get(){
        return ResponseEntity.ok(study_HoursService.findAll());
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Study_HoursModel> getById(@PathVariable Long id){
        return study_HoursService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
