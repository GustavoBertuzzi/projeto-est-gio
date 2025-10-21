package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.PersonModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface AccessRepository extends JpaRepository<AccessModel, Long> {
    // Encontra um usuario registradop pelo Login
    Optional<AccessModel> findByLogin(String login);
    Optional<AccessModel> findByRequestID(String requestID);
}
