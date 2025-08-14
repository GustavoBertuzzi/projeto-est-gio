package br.com.hst.interniship.service;

import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.repository.AccessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class AccessService implements UserDetailsService {
    @Autowired
    AccessRepository accessRepository;
    @Autowired
    PasswordEncoder passwordEncoder;

    public AccessModel save(AccessModel accessModel) {
        accessModel.setPassword(passwordEncoder.encode(accessModel.getPassword()));
        return accessRepository.save(accessModel);
    }

    public List<AccessModel> findAll() {
        return accessRepository.findAll();
    }

    public Optional<AccessModel> findById(Long idAccess) {
        return accessRepository.findById(idAccess);
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        AccessModel accessModel = accessRepository.findByLogin(login).orElseThrow(
                () -> new RuntimeException("Login de usuário não encontrado")
        );
        return accessModel;
    }

    public AccessModel create(String login, String password) {

        AccessModel newAccessModel = new AccessModel();
        newAccessModel.setLogin(login);
        newAccessModel.setPassword(password);
        return accessRepository.save(newAccessModel);
    }
}
