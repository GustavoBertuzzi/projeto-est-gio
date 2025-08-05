package br.com.hst.interniship.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Service
@AllArgsConstructor
@NoArgsConstructor
public class MaterialService {

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PersonRepository personRepository;

    public List<MaterialModel> findAll() {
        return materialRepository.findAll();
    }

    public Optional<MaterialModel> findById(Long id) {
        return materialRepository.findById(id);
    }

    public MaterialModel save(MaterialModel material) {
        return materialRepository.save(material);
    }

    public void deleteById(Long id) {
        materialRepository.deleteById(id);
    }

    //Verificar existência de variáveis já existentes no banco de dados

    public MaterialModel update(Long id, MaterialModel dadosAtualizados){
        return materialRepository.findById(id).map(materialModel -> {
            materialModel.setMaterialCode(dadosAtualizados.getMaterialCode());
            materialModel.setMaterialName(dadosAtualizados.getMaterialName());

            return materialRepository.save(materialModel);
        }).orElseThrow(() -> new RuntimeException("Material não encontrado"));
    }

    //Teste pendente:
    public List<MaterialModel> findByDocument(String document) {
        return materialRepository.findByIdPerson(1l);
    }
}

