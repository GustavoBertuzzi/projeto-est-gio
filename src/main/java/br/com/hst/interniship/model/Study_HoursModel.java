package br.com.hst.interniship.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity(name = "study")
@Table(name = "study")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Study_HoursModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_study_hours;
    private double hours;
    private LocalDate dt_last_update;
}
