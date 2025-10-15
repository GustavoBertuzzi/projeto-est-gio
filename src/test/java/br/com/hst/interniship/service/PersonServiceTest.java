
/*package br.com.hst.interniship.service;
import br.com.hst.interniship.exception.ResourceNotFoundException;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)

class PersonServiceTest {
    @Mock
    private PersonRepository personRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private PersonService personService;
    private PersonModel person;
    @BeforeEach
    void setup() {
        // Criando PersonModel diretamente, que é compatível com o serviço
        person = new PersonModel();
        person.setIdPerson(1L);
        person.setName("Teste");
        person.setDocument("12345678");
        person.setPassword("senha123");
        person.setAge(25);
        person.setOcupation("dev");
    }
    @Test
    void save_encodesPasswordAndSaves() {
        when(passwordEncoder.encode("senha123")).thenReturn("encoded");
        when(personRepository.insertMaterial(any(PersonModel.class))).thenAnswer(i -> i.getArgument(0));
        PersonModel saved = personService.insertMaterial(person);
        assertThat(saved.getPassword()).isEqualTo("encoded");
        verify(passwordEncoder, times(1)).encode("senha123");
        verify(personRepository, times(1)).insertMaterial(any(PersonModel.class));
    }
    @Test
    void findById_returnsWhenFound() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        PersonModel result = personService.findById(1L);
        assertThat(result).isNotNull();
        assertThat(result.getIdPerson()).isEqualTo(1L);
    }
    @Test
    void findById_throwsWhenNotFound() {
        when(personRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> personService.findById(2L));
    }
    @Test
    void getByDocument_returnsWhenFound() {
        when(personRepository.findByDocument("12345678")).thenReturn(Optional.of(person));
        PersonModel result = personService.getByDocument("12345678");
        assertThat(result).isNotNull();
        assertThat(result.getDocument()).isEqualTo("12345678");
    }
    @Test
    void getByDocument_throwsWhenNotFound() {
        when(personRepository.findByDocument("nope")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> personService.getByDocument("nope"));
    }
    @Test
    void deleteById_deletesWhenExists() {
        when(personRepository.existsById(1L)).thenReturn(true);
        doNothing().when(personRepository).deleteById(1L);
        personService.deleteById(1L);
        verify(personRepository, times(1)).deleteById(1L);
    }
    @Test
    void deleteById_throwsWhenNotExists() {
        when(personRepository.existsById(2L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> personService.deleteById(2L));
    }
    @Test
    void update_updatesFieldsAndEncodesPasswordWhenProvided() {
        PersonModel updated = new PersonModel();
        updated.setName("Novo");
        updated.setDocument("87654321");
        updated.setAge(40);
        updated.setOcupation("senior");
        updated.setPassword("senha321");
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(passwordEncoder.encode("senha321")).thenReturn("encodedNew");
        when(personRepository.insertMaterial(any(PersonModel.class))).thenAnswer(i -> i.getArgument(0));
        PersonModel result = personService.update(1L, updated);
        assertThat(result.getName()).isEqualTo("Novo");
        assertThat(result.getDocument()).isEqualTo("87654321");
        assertThat(result.getAge()).isEqualTo(40);
        assertThat(result.getOcupation()).isEqualTo("senior");
        assertThat(result.getPassword()).isEqualTo("encodedNew");
        verify(passwordEncoder, times(1)).encode("senha321");
        verify(personRepository, times(1)).insertMaterial(any(PersonModel.class));
    }
    @Test
    void update_throwsWhenNotFound() {
        PersonModel updated = new PersonModel();
        updated.setName("Novo");
        when(personRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> personService.update(5L, updated));
    }
}
*/