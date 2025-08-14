package br.com.hst.interniship.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity(name = "person")
@Table(name = "person")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Data
public class PersonModel implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_person")
    private Long idPerson;

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 50, message = "Nome deve ter no máximo 50 caracteres")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Nome deve ter apenas letras")
    @Column(name="name_person", unique = true)
    private String name;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @NotBlank(message = "Documento é obrigatório")
    @Size(max = 10, message = "Documento deve ter no máximo 10 caracteres")
    @Column(name="document_person", unique = true)
    private String document;

    @Min(value = 0, message = "Idade não pode ser negativa")
    @Max(value = 999, message = "Idade deve ter no máximo 3 dígitos")
    @Column(name="age_person")
    private int age;

    @Size(max = 50, message = "Ocupação deve ter no máximo 50 caracteres")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]*$", message = "Ocupação deve ter apenas letras")
    @Column(name="ocupation_person")
    private String ocupation;

    @Column(name="date_person")
    private LocalDateTime dt_last_update;

    @PrePersist
    @PreUpdate
    public void updateTime() {
        this.dt_last_update = LocalDateTime.now();
    }

    @JsonIgnore
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @JsonIgnore
    @Override
    public String getUsername() {
        return document;  // o "username" aqui é o documento, pois é o que você usa para login
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return password;  // retorna a senha criptografada (não o documento!)
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isEnabled() {
        return true;
    }
}
