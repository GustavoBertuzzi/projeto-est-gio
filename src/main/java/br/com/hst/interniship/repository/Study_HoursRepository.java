package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.Study_HoursModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface Study_HoursRepository extends JpaRepository<Study_HoursModel, Long> {
    List<Study_HoursModel> findByPerson(PersonModel person);

    List<Study_HoursModel> findByPersonAndMaterial(PersonModel person, MaterialModel material);

    boolean existsByMaterial_IdMaterial(Long idMaterial);

    Optional<Study_HoursModel> findFirstByPersonAndMaterial(PersonModel person, MaterialModel material);

    List<Study_HoursModel> findAllByPerson(PersonModel personModel);
}
