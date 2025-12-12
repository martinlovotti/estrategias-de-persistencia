package ar.edu.unq.epersgeist.controller.dto.ubicacion;

import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.modelo.tipoUbicacion;

public record RecuperarUbicacionDTO(Long id,
                                    tipoUbicacion tipo,
                                    String nombre,
                                    Integer energia) {


    public static RecuperarUbicacionDTO desdeModelo(Ubicacion ubicacion) {
        return new RecuperarUbicacionDTO(
        ubicacion.getId(),
        ubicacion.getTipo(),
        ubicacion.getNombre(),
        ubicacion.getEnergia());
    }
}
