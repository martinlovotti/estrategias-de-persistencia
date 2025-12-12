package ar.edu.unq.epersgeist.controller.dto.espiritu;

import ar.edu.unq.epersgeist.controller.dto.ubicacion.RecuperarUbicacionDTO;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.tipoEspiritu;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

public record RecuperarEspirituDTO(Long id,
                                   tipoEspiritu tipo,
                                   String nombre,
                                   Integer nivelDeConexion,
                                   Long mediumId,
                                   RecuperarUbicacionDTO ubicacion,
                                   GeoJsonPoint coordenada
                                   ) {

    public static RecuperarEspirituDTO desdeModelo(Espiritu e){
        return new RecuperarEspirituDTO(
                e.getId(),
                e.getTipo(),
                e.getNombre(),
                e.getNivelDeConexion(),
                e.getMedium() != null ? e.getMedium().getId() : null,
                RecuperarUbicacionDTO.desdeModelo(e.getUbicacion()),
                e.getCoordenada()
        );
    }
}
