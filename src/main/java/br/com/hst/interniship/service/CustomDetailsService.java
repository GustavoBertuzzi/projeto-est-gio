package br.com.hst.interniship.service;

import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomDetailsService implements UserDetailsService {
    @Autowired
    private PersonRepository personRepository;

    @Override
    public UserDetails loadUserByUsername(String name) throws UsernameNotFoundException {
        return personRepository.findByName(name)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }
}
