package service;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import model.PersonModel;
import org.springframework.stereotype.Service;
import repository.MaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import model.MaterialModel;
import repository.PersonRepository;

import java.util.List;
import java.util.Optional;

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
            materialModel.setMaterial_code(dadosAtualizados.getMaterial_code());
            materialModel.setMaterial_name(dadosAtualizados.getMaterial_name());

            return materialRepository.save(materialModel);
        }).orElseThrow(() -> new RuntimeException("Material não encontrado"));
    }

    //Teste pendente:
    public List<MaterialModel> findByDocument(String document) {
        return materialRepository.findByPerson(document);
    }
}

