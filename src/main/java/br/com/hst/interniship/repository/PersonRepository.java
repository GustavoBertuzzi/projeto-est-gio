package br.com.hst.interniship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import br.com.hst.interniship.model.PersonModel;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<PersonModel, Long> {
    Optional<PersonModel> findByDocument(String document);
    Optional<PersonModel> findByName(String name);
}

