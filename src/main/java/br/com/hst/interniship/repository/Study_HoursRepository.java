package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.hst.interniship.model.Study_HoursModel;

import java.util.List;
import java.util.Optional;

public interface Study_HoursRepository extends JpaRepository<Study_HoursModel, Long> {
    List<Study_HoursModel> findByPerson(PersonModel person);
    List<Study_HoursModel> findByPersonAndMaterial(PersonModel person, MaterialModel material);
    boolean existsByMaterial_IdMaterial(Long idMaterial);

}


