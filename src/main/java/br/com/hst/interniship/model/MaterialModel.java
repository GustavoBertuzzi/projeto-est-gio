package br.com.hst.interniship.model;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity(name = "material")
@Table(name = "material")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MaterialModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_material", unique = true)
    private Long idMaterial;

    @NotNull(message = "id_person não pode ser nulo")
    @Column(name = "id_person")
    private Long idPerson;

    @NotBlank(message = "Código do material não pode ser vazio ou nulo")
    @Size(max = 3, message = "Código do material deve ter no máximo 3 caracteres")
    @Column(name = "material_code")
    private String materialCode;

    @NotBlank(message = "Nome do material não pode ser vazio ou nulo")
    @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
    @Column(name = "material_name")
    private String materialName;

    @NotBlank(message = "Fonte do Material não pode ser nulo ou vazio")
    @Column(name = "source")
    private String source;

    @Column(name = "dt_start")
    private LocalDate dtStart;

    @Column(name = "dt_end")
    private LocalDate dtEnd;

    @OneToMany(mappedBy = "material", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Study_HoursModel> studyHoursModelList;

    public MaterialModel(Long idMaterial,
                         Long idPerson,
                         String materialCode,
                         String materialName,
                         String source,
                         LocalDate dtStart,
                         LocalDate dtEnd) {

        this.idMaterial = idMaterial;
        this.idPerson = idPerson;
        this.materialCode = materialCode;
        this.materialName = materialName;
        this.source = source;
        this.dtStart = dtStart;
        this.dtEnd = dtEnd;
    }


    @PrePersist
    public void prePersist() {
        if (dtStart == null) {
            dtStart = LocalDate.now();
        }
        if (dtEnd == null) {
            dtEnd = LocalDate.now();
        }
    }

    @Override
    public String toString() {
        return "MaterialModel{" +
                "idMaterial=" + idMaterial +
                ", materialCode='" + materialCode + '\'' +
                ", materialName='" + materialName + '\'' +
                ", source='" + source + '\'' +
                ", idPerson=" + idPerson +
                '}';
    }

}
