package repository;

import model.MaterialModel;
import model.PersonModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<MaterialModel, Long> {
    List<MaterialModel> findByPerson(String document);
}
