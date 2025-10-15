package br.com.hst.interniship.model;

import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity(name = "person")
@Table(name = "person")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PersonModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_person")
    private Long idPerson;

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 50, message = "Nome deve ter no máximo 50 caracteres")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Nome deve ter apenas letras")
    @Column(name="name_person")
    private String name;

    @NotBlank(message = "Documento é obrigatório")
    @Size(max = 10, message = "Documento deve ter no máximo 10 caracteres")
    @Column(name="document_person", unique = true)
    private String document;

    @Min(value = 1, message = "Idade não pode ser negativa")
    @Max(value = 120, message = "Idade não deve ser maior que 120")
    @Column(name="age_person")
    private Integer age;

    @Size(max = 50, message = "Ocupação deve ter no máximo 50 caracteres")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]*$", message = "Ocupação deve ter apenas letras")
    @Column(name="ocupation_person")
    private String ocupation;

    @Column(name="date_person")
    private LocalDateTime dt_last_update;

    public PersonModel(String name, String document, Integer age, String ocupation) {
        this.name = name;
        this.document = document;
        this.age = age;
        this.ocupation = ocupation;
    }


    @PrePersist
    @PreUpdate
    public void updateTime() {
        this.dt_last_update = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "PersonModel{" +
                "idPerson=" + idPerson +
                ", name='" + name + '\'' +
                ", document='" + document + '\'' +
                ", age=" + age +
                ", ocupation='" + ocupation + '\'' +
                '}';
    }
}
