package ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity;


import ar.edu.unq.epersgeist.modelo.Medium;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Check;

import static jakarta.persistence.GenerationType.AUTO;

@Setter
@Getter
@ToString
@NoArgsConstructor
@Entity(name = "Medium")
@Table(name = "Medium")
public class MediumSQL {
    @Id
    @GeneratedValue(strategy = AUTO)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @NotNull
    @Check(constraints = "mana BETWEEN 0 AND mana_max")
    private Integer mana;

    @NotNull
    @Column(name = "mana_max")
    @Check(constraints = "mana_max >= 0")
    private Integer manaMax;

    @ManyToOne(optional = false)
    private UbicacionSQL ubicacion;


    public MediumSQL(Medium model){
        this.id = model.getId();
        this.nombre = model.getNombre();
        this.mana = model.getMana();
        this.manaMax = model.getManaMax();
        this.ubicacion = model.getUbicacion() == null ? null : new UbicacionSQL(model.getUbicacion());
    }

}
