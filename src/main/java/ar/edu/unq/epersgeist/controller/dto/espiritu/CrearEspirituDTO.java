package ar.edu.unq.epersgeist.controller.dto.espiritu;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.modelo.tipoEspiritu;

public record CrearEspirituDTO(String nombre,
                               tipoEspiritu tipo,
                               Integer nivelDeConexion,
                               Long ubicacionId) {

    public Espiritu aModelo(Ubicacion u){
        Espiritu e = new Espiritu(
                u,
                this.tipo,
                this.nivelDeConexion,
                this.nombre);
        return e;
    }

    public Espiritu aModelo(Ubicacion u, Medium m){
        Espiritu e = new Espiritu(
                u,
                this.tipo,
                this.nivelDeConexion,
                this.nombre);
        e.setMedium(m);
        return e;
    }

}
