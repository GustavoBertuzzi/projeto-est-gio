package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.PersonModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccessRepository extends JpaRepository<AccessModel, Long> {
    Optional<AccessModel> findByLogin(String login);

}
