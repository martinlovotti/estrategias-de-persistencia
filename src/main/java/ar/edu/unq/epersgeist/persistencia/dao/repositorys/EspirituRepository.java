package ar.edu.unq.epersgeist.persistencia.dao.repositorys;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.tipoEspiritu;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface EspirituRepository {
    Espiritu crear(Espiritu e);
    Espiritu recuperar(Long id);
    List<Espiritu> recuperarTodos();
    void actualizar(Espiritu e);
    void eliminar(Long id);
    List<Espiritu> espiritusDemoniacos(Sort.Direction d, Integer p, Integer c);
    List<Espiritu> recuperarTodosDelMedium(Medium medium, tipoEspiritu tipo);
    void dominar(Long espirituDominanteId, Long espirituADominarId);
    Espiritu espirituEnRangoDe(Long id, double lon, double lat, double distanciaEnMts);
}
