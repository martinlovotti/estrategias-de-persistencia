package ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity;

import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.modelo.tipoUbicacion;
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
@Entity
@Table(name = "Ubicacion")
public class UbicacionSQL {
    @Id
    @GeneratedValue(strategy = AUTO)
    private Long id;

    @NotNull
    private tipoUbicacion tipo;

    @NotNull
    @Check(constraints = "energia BETWEEN 0 AND 100")
    private Integer energia;

    @Column(unique = true, nullable = false)
    private String nombre;

    public static UbicacionSQL crear(Ubicacion model) {
        UbicacionSQL ubi = new UbicacionSQL();
        ubi.setNombre(model.getNombre());
        ubi.setEnergia(model.getEnergia());
        ubi.setTipo(model.getTipo());
        return ubi;
    }

    public UbicacionSQL(Ubicacion model) {
        this.id = model.getId();
        this.nombre = model.getNombre();
        this.energia = model.getEnergia();
        this.tipo = model.getTipo();
    }
}
