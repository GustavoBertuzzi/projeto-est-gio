package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.MaterialModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.Study_HoursModel;
import br.com.hst.interniship.model.dto.materialDTO.MaterialDTO;
import br.com.hst.interniship.repository.MaterialRepository;
import br.com.hst.interniship.repository.PersonRepository;
import br.com.hst.interniship.repository.Study_HoursRepository;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

@DataJpaTest
@ActiveProfiles("test")
public class MaterialServiceTest {

    @Mock
    EntityManager entityManager;
    @Mock
    PersonRepository personRepository;
    @Mock
    MaterialRepository materialRepository;
    @Mock
    Study_HoursRepository studyHoursRepository;
    @InjectMocks
    MaterialService materialService;

    private PersonModel createPerson() {
        PersonModel newPerson = new PersonModel();
        newPerson.setName("Carlos");
        newPerson.setAge(20);
        newPerson.setDocument("123456789");
        newPerson.setOcupation("Estagiário");
        newPerson.setPassword("12345");
        return newPerson;
    }

    MaterialDTO materialDTO = new MaterialDTO(
            null, 1L, "LUA", "Teste de Material", "Udemy.com",
            LocalDate.now(), null
    );

    @Test
    @DisplayName("Retorna 'Person not found at database' quando o documento da pessoa não existe")
    void save_whenPersonWasNotFound() {
        when(personRepository.findByDocument("123456789")).thenReturn(Optional.empty());

        MaterialDTO materialDTO1 = new MaterialDTO(
                null, 1L, "LUA", "Teste de Material", "Udemy.com",
                LocalDate.now(), null
        );

        BaseResponse response = materialService.save(materialDTO1);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.PERSON_NotFound.getCode());
        verify(materialRepository, never()).save(any(MaterialModel.class));
    }

    @Test
    @DisplayName("Retorna 'Material_AlreadyExists' quando um material já existe")
    void save_whenMaterialCodeAlreadyExists() {
        when(materialRepository.existsByMaterialCodeAndIdPerson("LUA", 1L))
                .thenReturn(true);

        BaseResponse response = materialService.save(materialDTO);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.MATERIAL_AlreadyExists.getCode());
        Mockito.verify(materialRepository, never()).save(any(MaterialModel.class));
    }

    @Test
    @DisplayName("Retorna 'Operation Successful' quando consegue criar um material")
    void save_Material() {
        when(materialRepository.existsByMaterialCodeAndIdPerson("LUA", 1L)).thenReturn(false);

        BaseResponse response = materialService.save(materialDTO);
        assertThat(response.getOperationCode()).isEqualTo(OperationCode.SUCCESSFUL_Operation.getCode());
        Mockito.verify(materialRepository, times(1)).save(any(MaterialModel.class));
    }




}
