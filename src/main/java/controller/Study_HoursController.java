package controller;

import model.PersonModel;
import model.Study_HoursModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import service.Study_HoursService;

import java.util.List;

@RestController
@RequestMapping("/study")

public class Study_HoursController {
    private Study_HoursService study_HoursService;

    public Study_HoursController (Study_HoursService study_HoursService){
        this.study_HoursService = study_HoursService;
    }

    @GetMapping("/get")
    public ResponseEntity<List<Study_HoursModel>>listar(){
        return ResponseEntity.ok(study_HoursService.findAll());
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Study_HoursModel>listar(@PathVariable Long id){
        return study_HoursService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
