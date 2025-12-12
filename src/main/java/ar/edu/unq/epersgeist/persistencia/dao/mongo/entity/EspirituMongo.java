package ar.edu.unq.epersgeist.persistencia.dao.mongo.entity;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;


@Getter @Setter @NoArgsConstructor
@Document("Espiritu")
public class EspirituMongo {
    @Id
    private Long id;
    private Long idSQL;
    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint coordenada;

    public EspirituMongo(Long id, GeoJsonPoint coordenada) {
        this.id = id;
        this.coordenada = coordenada;
    }

    public static EspirituMongo crearDesde(Espiritu model) {
        EspirituMongo mongo = new EspirituMongo();
        mongo.setCoordenada(model.getCoordenada());
        return mongo;
    }
}
