package ar.edu.unq.epersgeist.controller.dto.busqueda;

import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;
import lombok.*;

public record ResultadoBusquedaDTO( String nombre,
                                    String tipo,
                                    String descripcion,
                                    String coordenadas,
                                    float score) {

    public static ResultadoBusquedaDTO desdeEspiritu(EspirituES entidad) {
        return new ResultadoBusquedaDTO(
                entidad.getNombre(),
                entidad.getTipo(),
                entidad.getDescripcion(),
                entidad.getCoordenada(),
                entidad.getScoreDeBusqueda());
    }
    public static ResultadoBusquedaDTO desdeUbicacion(UbicacionES entidad) {
        return new ResultadoBusquedaDTO(
                entidad.getNombre(),
                entidad.getTipo(),
                entidad.getDescripcion(),
                entidad.getCoordenada(),
                entidad.getScoreDeBusqueda());
    }
}
