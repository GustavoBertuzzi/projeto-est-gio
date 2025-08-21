package br.com.hst.interniship.model;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "study")
@Table(name = "study")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Study_HoursModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_study_hours")
    private Long id_study_hours;

    @NotNull(message = "O campo 'hours' não pode ser nulo")
    private Double hours;

    @Column(name = "dt_last_update")
    private LocalDateTime dt_last_update;

    @ManyToOne
    @JoinColumn(name = "id_person", nullable = false)
    private PersonModel person;

    @ManyToOne
    @JoinColumn(name = "id_material", nullable = false)
    @JsonBackReference
    private MaterialModel material;

    @PrePersist
    @PreUpdate
    public void setLastUpdate() {
        this.dt_last_update = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Study_HoursModel{" +
                "idStudyHours=" + id_study_hours +
                ", hours=" + hours +
                ", person=" + (person != null ? person.getIdPerson() : null) +
                ", material=" + (material != null ? material.getIdMaterial() : null) +
                '}';
    }

}
