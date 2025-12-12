package ar.edu.unq.epersgeist.persistencia.dao.neo.entity;

import ar.edu.unq.epersgeist.modelo.Ubicacion;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@ToString
@Setter
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)

@Node(primaryLabel = "Ubicacion")
public class UbicacionNeo4J {
    @Id
    private Long id;
    private Long idSQL;
    private String nombre;

    @Relationship(type = "CONECTADA", direction = Relationship.Direction.OUTGOING)
    private Set<ConexionPsionicaNeo4J> conexiones = new HashSet<>();

    public UbicacionNeo4J(Ubicacion model){
        this.id = model.getId();
        this.idSQL = model.getId();
        this.nombre = model.getNombre();
        this.conexiones = model.getConexiones()
                .stream()
                .map(conexion -> {
                    UbicacionNeo4J conectadaNeo4J = new UbicacionNeo4J();
                    conectadaNeo4J.setId(conexion.getDestino().getId());
                    conectadaNeo4J.setIdSQL(conexion.getDestino().getId());
                    conectadaNeo4J.setNombre(conexion.getDestino().getNombre());
                    ConexionPsionicaNeo4J conexionNeo4j = new ConexionPsionicaNeo4J(conectadaNeo4J, conexion.getCostoMana());
                    conexionNeo4j.setId(conexion.getId());
                    return conexionNeo4j;
                })
                .filter(conexion -> conexion.getDestino().getId() != model.getId())
                .collect(Collectors.toSet());
    }
}
