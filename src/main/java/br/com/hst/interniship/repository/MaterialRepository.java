package br.com.hst.interniship.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;

import java.util.List;

public interface MaterialRepository extends JpaRepository<MaterialModel, Long> {
    List<MaterialModel> findByPerson(String document);
}
