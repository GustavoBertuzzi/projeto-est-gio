package br.com.hst.interniship.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.repository.PersonRepository;

@Service
public class AuthService implements UserDetailsService {
    @Autowired
    PersonRepository personRepository;

    @Override
    public UserDetails loadUserByUsername(String document) throws UsernameNotFoundException {
        PersonModel personModel =
        (PersonModel) personRepository.findByDocument(document);
        if (personModel == null) {
            throw new UsernameNotFoundException("Usuário não encontrado");
        }

        return personModel;
    }

}
