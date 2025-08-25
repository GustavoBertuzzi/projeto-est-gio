package br.com.hst.interniship.repository;

import br.com.hst.interniship.model.PersonModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonRepositoryTest {

    @Mock
    private PersonRepository personRepository;

    @Test
    void findByDocument_returnsPersonWhenFound() {
        PersonModel p = new PersonModel();
        p.setIdPerson(1L);
        p.setName("Joao");
        p.setDocument("12345678");

        when(personRepository.findByDocument("12345678")).thenReturn(Optional.of(p));

        Optional<PersonModel> result = personRepository.findByDocument("12345678");

        assertTrue(result.isPresent());
        assertEquals("12345678", result.get().getDocument());
        assertEquals("Joao", result.get().getName());
        verify(personRepository, times(1)).findByDocument("12345678");
    }

    @Test
    void findByDocument_returnsEmptyWhenNotFound() {
        when(personRepository.findByDocument("noexist")).thenReturn(Optional.empty());

        Optional<PersonModel> result = personRepository.findByDocument("noexist");

        assertFalse(result.isPresent());
        verify(personRepository, times(1)).findByDocument("noexist");
    }

    @Test
    void findByName_returnsPersonWhenFound() {
        PersonModel p = new PersonModel();
        p.setIdPerson(2L);
        p.setName("Maria");
        p.setDocument("98765432");

        when(personRepository.findByName("Maria")).thenReturn(Optional.of(p));

        Optional<PersonModel> result = personRepository.findByName("Maria");

        assertTrue(result.isPresent());
        assertEquals("Maria", result.get().getName());
        assertEquals("98765432", result.get().getDocument());
        verify(personRepository, times(1)).findByName("Maria");
    }

    @Test
    void findByName_returnsEmptyWhenNotFound() {
        when(personRepository.findByName("Unknown")).thenReturn(Optional.empty());

        Optional<PersonModel> result = personRepository.findByName("Unknown");

        assertFalse(result.isPresent());
        verify(personRepository, times(1)).findByName("Unknown");
    }
}