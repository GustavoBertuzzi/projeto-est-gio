package br.com.hst.interniship.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.hst.interniship.model.PersonModel;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface PersonRepository extends JpaRepository<PersonModel, Long> {
    Optional<PersonModel> findByDocument(String document);

    Optional<PersonModel> findByName(String name);

    boolean existsByDocument(String document);

    @Autowired
    PersonRepository personRepository = null;

}
