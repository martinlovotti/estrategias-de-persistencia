package ar.edu.unq.epersgeist.controller.dto.medium;

import ar.edu.unq.epersgeist.controller.dto.ubicacion.RecuperarUbicacionDTO;
import ar.edu.unq.epersgeist.modelo.Medium;


public record RecuperarMediumDTO(Long id,
                                 String nombre,
                                 Integer manaMax,
                                 Integer mana,
                                 Long ubicacionId,
                                 RecuperarUbicacionDTO ubicacion) {

    public static RecuperarMediumDTO desdeModelo(Medium medium) {
        return new RecuperarMediumDTO(
                medium.getId(),
                medium.getNombre(),
                medium.getManaMax(),
                medium.getMana(),
                medium.getUbicacion().getId(),
                RecuperarUbicacionDTO.desdeModelo(medium.getUbicacion()));
    }
}
