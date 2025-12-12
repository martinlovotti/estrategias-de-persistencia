package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.NivelDeConexionMaximoException;

import java.io.Serializable;

public class Espiritu implements Serializable {

    private Long id;
    private String tipo;
    private Integer nivelDeConexion;
    private String nombre;

    public Espiritu(String tipo, Integer nivelDeConexion, String nombre) {
        this.tipo = tipo;
        this.nivelDeConexion = nivelDeConexion;
        this.nombre = nombre;
    }

    public Espiritu(Long id, String tipo, Integer nivelDeConexion, String nombre) {
        this.id = id;
        this.tipo = tipo;
        this.nivelDeConexion = nivelDeConexion;
        this.nombre = nombre;
    }

    public Medium aumentarConexion(Medium medium) {
        if(getNivelDeConexion()==100) {
            throw new NivelDeConexionMaximoException();
        }
        this.nivelDeConexion = getNivelDeConexion() + 10;
        medium.conectarseAEspiritu(this);
        return medium;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getNivelDeConexion() {
        return nivelDeConexion;
    }

    public String getNombre() {
        return nombre;
    }
}