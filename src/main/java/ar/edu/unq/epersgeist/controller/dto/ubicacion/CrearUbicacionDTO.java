package ar.edu.unq.epersgeist.controller.dto.ubicacion;

import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.modelo.tipoUbicacion;

public record CrearUbicacionDTO(String nombre,
                                int energia,
                                tipoUbicacion tipo) {

    public Ubicacion aModelo() {
        return new Ubicacion(this.nombre, this.energia, this.tipo);
    }
}
