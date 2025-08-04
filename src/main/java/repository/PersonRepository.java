package repository;

import model.PersonModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

public interface PersonRepository extends JpaRepository<PersonModel, Long> {
    UserDetails findByDocument(String document);
}
