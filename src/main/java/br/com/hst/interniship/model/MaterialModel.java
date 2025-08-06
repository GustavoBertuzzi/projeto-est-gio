package br.com.hst.interniship.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
    @Column(name = "id_material", unique = true)
    private Long idMaterial;

    @NotNull(message = "id_person não pode ser nulo")
    @Column(name = "id_person")
    private Long idPerson;

    @NotBlank(message = "Código do material não pode ser vazio")
    @Size(max = 3, message = "Código do material deve ter no máximo 3 caracteres")
    @Column(name = "material_code")
    private String materialCode;

    @NotBlank(message = "Nome do material não pode ser vazio")
    @Size(max = 50, message = "Nome do material deve ter no máximo 50 caracteres")
    @Column(name = "material_name")
    private String materialName;

    @NotBlank(message = "Não pode ser vazio")
    @Column(name = "source")
    private String source;

    @Column(name = "dt_start")
    private LocalDate dtStart;

    @Column(name = "dt_end")
    private LocalDate dtEnd;

    @PrePersist
    public void prePersist() {
        if (dtStart == null) {
            dtStart = LocalDate.now();
        }
    }
}
