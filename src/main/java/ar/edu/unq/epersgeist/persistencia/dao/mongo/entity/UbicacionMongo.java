package ar.edu.unq.epersgeist.persistencia.dao.mongo.entity;

import ar.edu.unq.epersgeist.modelo.Ubicacion;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;


@Getter
@Setter
@NoArgsConstructor
@Document("Ubicacion")
public class UbicacionMongo {

    @Id
    private Long id;
    private String nombre;
    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPolygon area;

    public UbicacionMongo(String nombre, GeoJsonPolygon area) {
        this.nombre = nombre;
        this.area = area;
    }

    public UbicacionMongo(Ubicacion model){
        this.setId(model.getId());
        this.setNombre(model.getNombre());
        this.setArea(model.getArea());
    }
}
