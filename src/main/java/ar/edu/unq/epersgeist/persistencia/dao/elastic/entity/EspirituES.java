package ar.edu.unq.epersgeist.persistencia.dao.elastic.entity;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.GeoPointField;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "epergeist-espiritus")
public class EspirituES {
    @Id
    private String id;

    @Field(type = FieldType.Text)
    private String nombre;

    @Field(type = FieldType.Keyword)
    private String tipo;

    @Field(type = FieldType.Text)
    private String descripcion;

    @GeoPointField
    private String coordenada;

    @Transient
    private float scoreDeBusqueda;

    //CONSTRUCTOR MANUAL (Solo para el DataSeeder)
    public EspirituES(String id, String nombre, String tipo, String descripcion, String coordenada) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.coordenada = coordenada;
    }

    public static EspirituES crearDesde(Espiritu model) {
        EspirituES espirituES = new EspirituES();
        espirituES.setId(model.getId().toString());
        espirituES.setNombre(model.getNombre());
        espirituES.setTipo(model.getTipo() != null ? model.getTipo().name() : null);
        espirituES.setDescripcion("Nivel de conexión: " + model.getNivelDeConexion() + " " + model.getDescripcion());

        if (model.getCoordenada() != null) {
            double lat = model.getCoordenada().getCoordinates().get(1); //GeoJsonPoint: [lon, lat]
            double lon = model.getCoordenada().getCoordinates().get(0);
            espirituES.setCoordenada(lat + "," + lon); // formato "lat,lon"
        }

        return espirituES;
    }

    public EspirituES(Espiritu model) {
        this.id = model.getId().toString();
        this.nombre = model.getNombre();
        this.tipo = model.getTipo() != null ? model.getTipo().name() : null;
        this.descripcion = "Nivel de conexión: " + model.getNivelDeConexion();
        if (model.getCoordenada() != null) {
            double lat = model.getCoordenada().getCoordinates().get(1);
            double lon = model.getCoordenada().getCoordinates().get(0);
            this.coordenada = lat + "," + lon; // formato "lat,lon"
        }
    }
}
