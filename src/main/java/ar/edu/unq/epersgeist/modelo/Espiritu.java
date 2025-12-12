package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituDominanteNoPuedeSerDominado;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoEstaLibreODiferenteUbicacion;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituDominadoException;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;


@Data
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString()
public class Espiritu{

    private Long id;
    private tipoEspiritu tipo;
    private Integer nivelDeConexion;
    private String nombre;
    private Ubicacion ubicacion;
    private Medium medium;
    private GeoJsonPoint coordenada;
    private Espiritu dominador;
    private String descripcion;

    public Espiritu(Ubicacion ubicacion, tipoEspiritu tipo, Integer nivelDeConexion, String nombre) {
        if (ubicacion == null || tipo == null || nivelDeConexion == null || nivelDeConexion < 0 || nivelDeConexion > 100 || nombre == null) {
            throw new IllegalArgumentException("campos invalidos");
        }
        this.tipo = tipo;
        this.nivelDeConexion = nivelDeConexion;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.medium = null;
        this.coordenada = null;
        this.dominador = null;

    }

    public Espiritu(Ubicacion ubicacion, tipoEspiritu tipo, Integer nivelDeConexion, String nombre, GeoJsonPoint coordenada, String descripcion) {
        if (ubicacion == null || tipo == null || nivelDeConexion == null || nivelDeConexion < 0 || nivelDeConexion > 100 || nombre == null) {
            throw new IllegalArgumentException("campos invalidos");
        }
        this.tipo = tipo;
        this.nivelDeConexion = nivelDeConexion;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.medium = null;
        this.coordenada = coordenada;
        this.dominador = null;
        this.descripcion = descripcion;
    }

    public void dominar(Espiritu e){
        if(esPosibleDominar(e)){
            e.setDominador(this);
        }else{ throw new EspirituDominanteNoPuedeSerDominado();}
    }

    public boolean esDominado(){
        return this.getDominador() != null;
    }

    public boolean esPosibleDominar(Espiritu e){
        return e.esLibre() && !this.estaSiendoDominadoPor(e) && e.getNivelDeConexion() < 50;
    }

    public boolean estaSiendoDominadoPor(Espiritu posibleDominador) {
        return this.dominador != null &&
                this.dominador.getId() != null &&
                posibleDominador.getId() != null &&
                this.dominador.getId().equals(posibleDominador.getId());
    }


    public void fortalecerConexion(Integer manaDelMedium) {
        Integer nivel = this.nivelDeConexion;
        if ((nivel += (int) (manaDelMedium * 0.2)) >= 100) {
            this.nivelDeConexion = 100;
        } else {
            this.nivelDeConexion += (int) (manaDelMedium * 0.2);
        }
    }

    public void incrementarConexion(Integer cant) {
        if (nivelDeConexion+cant>100) {
            nivelDeConexion = 100;
        } else {
            nivelDeConexion+=cant;
        }
    }

    public void reducirConexion(Integer cant) {
        if (nivelDeConexion-cant < 0) {
            nivelDeConexion = 0;
        } else {
            nivelDeConexion-=cant;
        }
    }

    public void realizarConexion(Medium m, Espiritu e){
        String ubicacionMedium = m.getNombreUbicacion();
        String ubicacionEspiritu = e.getNombreUbicacion();
        if(e.esDominado()){
            throw new EspirituDominadoException ();
        }
        else if (ubicacionEspiritu.equals(ubicacionMedium) && e.esLibre()){
            e.fortalecerConexion(m.getMana());
            e.conectarConMedium(m);
        }else {
            throw new EspirituNoEstaLibreODiferenteUbicacion();
        }
    }

    public void mover(Ubicacion ubicacion, GeoJsonPoint punto, Long mediumId) {
        if (this.getMedium().getId().equals(mediumId)) {
            this.setUbicacion(ubicacion);
            this.setCoordenada(punto);
            if(ubicacion.esSantuario() && this.esDemonio()){
                this.reducirConexion(10);
                if(this.nivelDeConexion==0){
                    this.setMedium(null);
                }
            }else if (ubicacion.esCementerio() && this.esAngelical()){
                this.reducirConexion(5);
                if(this.nivelDeConexion==0){
                    this.setMedium(null);
                }
            }

        }
    }

    public String getNombreUbicacion() {
        return ubicacion.getNombre();
    }

    public boolean esLibre() {
        return this.medium == null;
    }

    public void conectarConMedium(Medium mediumRecuperado) {
        this.medium = mediumRecuperado;
    }

    public void descansar() {
        if ((this.tipo == tipoEspiritu.ANGELICAL && this.ubicacion.getTipo() == tipoUbicacion.SANTUARIO)
                || (this.tipo == tipoEspiritu.DEMONIACO && this.ubicacion.getTipo() == tipoUbicacion.CEMENTERIO)) {
            this.incrementarConexion(this.ubicacion.getEnergia());
        }
    }

    public void liberarse() {
        setMedium(null);
    }

    public boolean esDemonio() {
        return this.getTipo() == tipoEspiritu.DEMONIACO;
    }

    public boolean esAngelical() {
        return this.getTipo() == tipoEspiritu.ANGELICAL;
    }
}
