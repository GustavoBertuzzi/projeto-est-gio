package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.MaterialModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<MaterialModel, Long> {

    // Retorna todos os materiais de uma pessoa pelo ID da pessoa
    List<MaterialModel> findByIdPerson(Long idPerson);

    // Retorna um material pelo código
    Optional<MaterialModel> findByMaterialCode(String materialCode);

    // Verifica se existe material com esse código para a pessoa
    boolean existsByMaterialCodeAndIdPerson(String materialCode, Long idPerson);

    // Verifica se existe material com esse código para a pessoa, exceto um ID específico
    boolean existsByMaterialCodeAndIdPersonAndIdMaterialNot(String materialCode, Long idPerson, Long idMaterial);

    Optional<MaterialModel> findByIdPersonAndMaterialCode(Long idPerson, String materialCode);

    // Retorna materiais pelo documento da pessoa
    @Query("SELECT m FROM material m JOIN person p ON m.idPerson = p.idPerson WHERE p.document = :document")
    List<MaterialModel> findByPersonDocument(@Param("document") String document);

    // Retorna materiais filtrando por documento e código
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
