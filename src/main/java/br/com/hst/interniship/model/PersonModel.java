package br.com.hst.interniship.model;


import jakarta.persistence.*;
import lombok.*;
import org.springframework.cglib.core.Local;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Entity(name = "person")
@Table(name = "person")
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode

public class PersonModel implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_person;
    private String name;
    private String document;
    private int age;
    private String ocupation;
    private LocalDate dt_last_update;

    //PersonModel newPersonModel = new PersonModel(null, data.name(), data.document(), data.age(), data.ocupation(), null);
    public PersonModel(Long id_person, String name, String document, int age, String ocupation, LocalDate dt_last_update) {
        this.id_person = id_person;
        this.name = name;
        this.document = document;
        this.age = age;
        this.ocupation = ocupation;
        this.dt_last_update = LocalDate.now();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return "";
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
