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

    @NotBlank(message = "Name is required")
    @Size(max = 32, message = "Name must have at most 32 characters")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Name must contain only letters")
    @Column(name="name_person")
    private String name;

    @NotBlank(message = "Document is required")
    @Size(max = 32, message = "Document must have at most 32 characters")
    @Pattern(regexp = "^[0-9]+$", message = "Document must contain only numbers")
    @Column(name="document_person", unique = true)
    private String document;

    @Min(value = 1, message = "Age cannot be negative")
    @Max(value = 120, message = "Age cannot be greater than 120")
    @Column(name="age_person")
    private Integer age;

    @Size(max = 32, message = "Occupation must have at most 32 characters")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]*$", message = "Occupation must contain only letters")
    @Column(name="occupation_person")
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

    public Long getId() {
        return idPerson;
    }

    private PersonModel insertPersonInDatabase(String document, String name, int age, String ocupation) {
        PersonModel person = new PersonModel(name, document, age, ocupation);
        return personRepository.save(person);
    }

}
