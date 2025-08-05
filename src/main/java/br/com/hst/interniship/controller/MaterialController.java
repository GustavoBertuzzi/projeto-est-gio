package br.com.hst.interniship.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.service.MaterialService;

import java.util.List;

@RestController
@RequestMapping(name = "/material")
public class MaterialController {
    @Autowired
    MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    //Salvar Material estudado (/material/insert)
    @PostMapping("/insert")
    public ResponseEntity<MaterialModel> insert(@RequestBody @Valid MaterialModel materialModel) {
        return ResponseEntity.ok(materialService.save(materialModel));
    }

    //Atualizar Material estudado (/material/update)
    @PutMapping("/update/{id}")
    public ResponseEntity<MaterialModel> update(@PathVariable Long id, @RequestBody @Valid MaterialModel materialModel) {
        return ResponseEntity.ok(materialService.update(id, materialModel));
    }
    
    //Trazer Material estudado (/material/get)
    //TESTAR E CORRIGIR
    @GetMapping("/get/{document}")
    public ResponseEntity<List<MaterialModel>> get (@PathVariable String document, @RequestBody @Valid MaterialModel materialModel) {
        return ResponseEntity.ok(materialService.findByDocument(document));
    }

    //Remover material de uma pessoa (/material/delete)
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<MaterialModel> delete(@PathVariable Long id) {
        materialService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
