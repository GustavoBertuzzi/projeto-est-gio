package br.com.hst.interniship.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.hst.interniship.model.MaterialModel;

public interface MaterialRepository extends JpaRepository<MaterialModel, Long> {
    List<MaterialModel> findByIdPerson(Long idperson);
    Optional<MaterialModel> findByMaterialCode(String MaterialCode);
}
