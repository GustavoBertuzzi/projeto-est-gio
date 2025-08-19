package br.com.hst.interniship.service;

import br.com.hst.interniship.repository.AccessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.repository.PersonRepository;

import java.util.Optional;

@Service
@Primary
public class AuthService implements UserDetailsService {

    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private AccessRepository accessRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return loadUserByLogin(username);
        //uso obrigatório por parte do UserDetails, por isso não **apagar**
    }

    public UserDetails loadUserByLogin(String login) {
        return accessRepository.findByLogin(login).orElseThrow(
                () -> new UsernameNotFoundException("Usuario nao encontrado com o LOGIN: " + login)
        );
    }

    public UserDetails loadUserByDocument(String document) {
        return personRepository.findByDocument(document)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado com documento: " + document));
    }


}


