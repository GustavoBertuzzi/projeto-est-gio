package br.com.hst.interniship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import br.com.hst.interniship.model.PersonModel;

public interface PersonRepository extends JpaRepository<PersonModel, Long> {
    UserDetails findByDocument(String document);
}
