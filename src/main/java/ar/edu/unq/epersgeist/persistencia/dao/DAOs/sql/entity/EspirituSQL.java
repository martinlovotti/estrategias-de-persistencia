package ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.tipoEspiritu;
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
@Entity(name = "Espiritu")
@Table(name = "Espiritu")
public class EspirituSQL {
    @Id
    @GeneratedValue(strategy = AUTO)
    private long id;

    @Column(nullable = false)
    private tipoEspiritu tipo;

    @NotNull
    @Check(constraints = "nivel_de_conexion BETWEEN 0 AND 100")
    private Integer nivelDeConexion;

    @NotNull(message = "El nombre no puede ser nulo")
    private String nombre;

    @ManyToOne(optional = false)
    private UbicacionSQL ubicacion;

    @ManyToOne
    private MediumSQL medium;

    @OneToOne
    private EspirituSQL dominador;


    public static EspirituSQL crearDesde(Espiritu model) {
        EspirituSQL espirituSQL = new EspirituSQL();
        espirituSQL.setTipo(model.getTipo());
        espirituSQL.setUbicacion(model.getUbicacion() == null ? null : new UbicacionSQL(model.getUbicacion()));
        espirituSQL.setNivelDeConexion(model.getNivelDeConexion());
        espirituSQL.setNombre(model.getNombre());
        espirituSQL.setMedium(model.getMedium() == null? null : new MediumSQL(model.getMedium()));
        espirituSQL.setDominador(model.getDominador() == null? null : new EspirituSQL(model.getDominador()));
        return espirituSQL;
    }

    public EspirituSQL(Espiritu model){
        this.id = model.getId();
        this.tipo = model.getTipo();
        this.medium = model.getMedium() == null ? null : new MediumSQL(model.getMedium());
        this.ubicacion = model.getUbicacion() == null ? null : new UbicacionSQL(model.getUbicacion());
        this.nivelDeConexion = model.getNivelDeConexion();
        this.nombre = model.getNombre();
        this.dominador = model.getDominador() == null ? null : new EspirituSQL(model.getDominador());
    }
}
