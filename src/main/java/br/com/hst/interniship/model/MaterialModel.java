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
    @Column(name="id_material")
    private Long idMaterial;
    
    @Column(name="id_person")
    private Long idPerson;
    
    @Column(name="material_code")
    private String materialCode;
    
    @Column(name="material_name")
    private String materialName;
    
    @Column(name="source")
    private String source;
    
    @Column(name="dt_start")
    private LocalDate dtStart;
    
    @Column(name="dt_end")
    private LocalDate dtEnd;
}
