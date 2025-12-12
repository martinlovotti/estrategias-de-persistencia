package ar.edu.unq.epersgeist.persistencia.dao.repositorys;

import ar.edu.unq.epersgeist.modelo.Medium;

import java.util.List;

public interface MediumRespository {
    Medium crear(Medium medium);
    Medium recuperar(Long mediumId);
    List<Medium> recuperarTodos();
    void actualizar(Medium medium);
    void eliminar(Medium medium);
    Medium mediumEnRangoDe(Long id, double lon, double lat, double distanciaEnMts);
}
