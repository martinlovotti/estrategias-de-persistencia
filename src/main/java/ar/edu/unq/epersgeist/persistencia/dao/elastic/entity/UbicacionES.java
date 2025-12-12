package ar.edu.unq.epersgeist.persistencia.dao.elastic.entity;

import ar.edu.unq.epersgeist.modelo.Ubicacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.elasticsearch.annotations.*;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "epergeist-ubicaciones")
public class UbicacionES {
    @Id private String id;

    @Field(type = FieldType.Text)
    private String nombre;

    @Field(type = FieldType.Keyword)
    private String tipo; // "Santuario", "Cementerio"

    @Field(type = FieldType.Integer)
    private int energia;

    @Field(type = FieldType.Text)
    private String descripcion;

    @GeoPointField
    private String coordenada;

    @Transient
    private float scoreDeBusqueda;

    //CONSTRUCTOR MANUAL (Solo para el DataSeeder)
    public UbicacionES(String id, String nombre, String tipo, int energia, String descripcion, String coordenada) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.energia = energia;
        this.descripcion = descripcion;
        this.coordenada = coordenada;
    }

    public static UbicacionES crearDesde(Ubicacion model) {
        UbicacionES uES = new UbicacionES();
        uES.setId(model.getId().toString());
        uES.setNombre(model.getNombre());
        uES.setTipo(model.getTipo() != null ? model.getTipo().name() : null);
        uES.setEnergia(model.getEnergia());
        uES.setDescripcion(model.getDescripcion());
        uES.setCoordenada(calcularCentro(model.getArea()));
        return uES;
    }

    public static String calcularCentro(GeoJsonPolygon polygon) {
        if (polygon == null || polygon.getPoints().isEmpty()) {
            return "0,0"; // O null, según el manejo de errores
        }

        List<Point> puntos = polygon.getPoints();
        double sumLat = 0;
        double sumLon = 0;

        for (Point p : puntos) {
            sumLat += p.getY();
            sumLon += p.getX();
        }

        double centroLat = sumLat / puntos.size();
        double centroLon = sumLon / puntos.size();

        return centroLat + "," + centroLon;
    }
}
