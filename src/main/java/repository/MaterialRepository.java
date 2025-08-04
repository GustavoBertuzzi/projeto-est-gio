package repository;

import model.MaterialModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<MaterialModel, Long> {


}
