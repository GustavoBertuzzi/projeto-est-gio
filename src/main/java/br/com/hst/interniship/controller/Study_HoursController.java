package br.com.hst.interniship.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.hst.interniship.model.PersonModel;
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
    public ResponseEntity<Study_HoursModel> launch(@RequestBody @Valid Study_HoursModel studyHoursModel) {
        return ResponseEntity.ok(study_HoursService.save(studyHoursModel));
    }

    //Apagar Horas de Estudo  (/study/delete)
    /*Validar se o código do material e o documento da pessoa já existem na base e se já estão relacionados
		- Se receber apenas o document, apagar todos as horas daquela pessoa*/
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Study_HoursModel> delete(@PathVariable Long id) {
        study_HoursService.deleteById(id);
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
