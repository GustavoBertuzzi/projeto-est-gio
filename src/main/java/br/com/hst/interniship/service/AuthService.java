package br.com.hst.interniship.service;

import br.com.hst.interniship.repository.AccessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import br.com.hst.interniship.repository.PersonRepository;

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
    }

    public UserDetails loadUserByLogin(String login) {
        return accessRepository.findByLogin(login).orElseThrow(
                () -> new UsernameNotFoundException("User not found with LOGIN: " + login)
        );
    }

    public void findByRequestID(String requestID) {
        accessRepository.findByRequestID(requestID)
                .orElseThrow(() -> new RuntimeException("RequestId not found: " + requestID));
    }

}
