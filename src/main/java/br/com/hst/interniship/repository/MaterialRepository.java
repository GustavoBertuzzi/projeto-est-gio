package br.com.hst.interniship.repository;

import java.util.List;
import java.util.Optional;

import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.hst.interniship.model.MaterialModel;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialRepository extends JpaRepository<MaterialModel, Long> {
    Optional<MaterialModel> findByMaterialCode(String MaterialCode);
    boolean existsByMaterialCodeAndIdPerson(String materialCode, Long idPerson);

    boolean existsByMaterialCodeAndIdPersonAndIdMaterialNot(String materialCode, Long idPerson, Long idMaterial);
    Optional<MaterialModel> findByIdPersonAndMaterialCode(Long idPerson, String materialCode);
    List<MaterialModel> findByIdPerson(Long idPerson);

    @Query("SELECT m FROM material m JOIN person p ON m.idPerson = p.idPerson WHERE p.document = :document")
    List<MaterialModel> findByPersonDocument(@Param("document") String document);


    @Query("""
        SELECT m
        FROM material m
        JOIN person p ON m.idPerson = p.idPerson
        WHERE p.document = :document
          AND m.materialCode = :materialCode
    """)
    Optional<MaterialModel> findByDocumentAndMaterialCode(
            @Param("document") String document,
            @Param("materialCode") String materialCode
    );


}
