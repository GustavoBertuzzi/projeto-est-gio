package br.com.hst.interniship.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity(name = "material")
@Table(name = "material")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class MaterialModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_material;
    private String material_code;
    private String material_name;
    private String source;
    private LocalDate dt_start;
    private LocalDate dt_end;
}
