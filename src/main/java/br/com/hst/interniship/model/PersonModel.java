package br.com.hst.interniship.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import static br.com.hst.interniship.repository.PersonRepository.personRepository;

@Entity(name = "person")
@Table(name = "person")
@Getter
@Setter
public class PersonModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_person")
    private Long idPerson;

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 32, message = "Nome deve ter no máximo 32 caracteres")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Nome deve ter apenas letras")
    @Column(name="name_person")
    private String name;

    @NotBlank(message = "Documento é obrigatório")
    @Size(max = 32, message = "Documento deve ter no máximo 32 caracteres")
    @Pattern(regexp = "^[0-9]+$", message = "Documento deve conter apenas números")
    @Column(name="document_person", unique = true)
    private String document;

    @Min(value = 1, message = "Idade não pode ser negativa")
    @Max(value = 120, message = "Idade não deve ser maior que 120")
    @Column(name="age_person")
    private Integer age;

    @Size(max = 32, message = "Ocupação deve ter no máximo 32 caracteres")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]*$", message = "Ocupação deve ter apenas letras")
    @Column(name="ocupation_person")
    private String ocupation;

    @Column(name="dt_last_update")
    private LocalDateTime dt_last_update;

    public PersonModel(String name, String document, Integer age, String ocupation) {
        this.name = name;
        this.document = document;
        this.age = age;
        this.ocupation = ocupation;
    }

    public PersonModel() {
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

    public LocalDateTime getDtLastUpdate() {
        return dt_last_update;
    }

    public void setDtLastUpdate(LocalDateTime now) {
        this.dt_last_update = now;
    }

    public Long getId() {
        return idPerson;
    }


    private PersonModel insertPersonInDatabase(String document, String name, int age, String ocupation) {
        PersonModel person = new PersonModel(name, document, age, ocupation);
        return personRepository.save(person);
    }

}
