package ar.edu.unq.epersgeist.persistencia.dao.neo.entity;

import lombok.*;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;


@Getter @Setter @ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)

@RelationshipProperties
public class ConexionPsionicaNeo4J {
    @Id @GeneratedValue
    private Long id;

    @TargetNode
    private UbicacionNeo4J destino;

    private Long costoMana;

    public ConexionPsionicaNeo4J(UbicacionNeo4J ubicacionNeo4J, Long costoMana) {
        if (costoMana < 0 || costoMana > 100) {
            throw new IllegalArgumentException("El costo de maná debe estar entre 0 y 100.");
        }
        this.destino = ubicacionNeo4J;
        this.costoMana = costoMana;
    }

}

