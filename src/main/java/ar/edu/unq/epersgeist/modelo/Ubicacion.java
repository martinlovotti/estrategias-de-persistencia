package ar.edu.unq.epersgeist.modelo;


import lombok.*;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;

import java.util.HashSet;
import java.util.Set;

@Getter @Setter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ubicacion{
    private Long id;
    private tipoUbicacion tipo;
    private Integer energia;
    private String nombre;
    private Set<ConexionPsionica> conexiones = new HashSet<>();
    private GeoJsonPolygon area;
    private String descripcion;

    public Ubicacion(String nombre, int energia, tipoUbicacion tipo) {
        if (nombre == null || nombre == "" || energia < 0 || tipo == null){
            throw new IllegalArgumentException("campos invalidos");
        }
        this.nombre = nombre;
        this.energia = energia;
        this.tipo = tipo;
    }

    public Ubicacion(String nombre, int energia, tipoUbicacion tipo, GeoJsonPolygon area, String descripcion) {
        if (nombre == null || nombre == "" || energia < 0 || tipo == null){
            throw new IllegalArgumentException("campos invalidos");
        }
        this.nombre = nombre;
        this.energia = energia;
        this.tipo = tipo;
        this.area = area;
        this.descripcion = descripcion;
    }

    public Ubicacion(String nombre) {
        if (nombre == null || nombre == "") {
            throw new IllegalArgumentException("campos invalidos");
        }
        this.nombre = nombre;
    }

    public boolean esSantuario() {
        return this.getTipo() == tipoUbicacion.SANTUARIO;
    }

    public boolean esCementerio() {
        return this.getTipo() == tipoUbicacion.CEMENTERIO;
    }

    public void agregarConexion(ConexionPsionica conexion){
        this.conexiones.add(conexion);
    }

    public void conectar(Ubicacion destino, Long costo) {
        ConexionPsionica nuevaConexion = new ConexionPsionica(destino, costo);
        agregarConexion(nuevaConexion);
    }

}
