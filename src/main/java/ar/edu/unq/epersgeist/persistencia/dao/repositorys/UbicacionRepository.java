package ar.edu.unq.epersgeist.persistencia.dao.repositorys;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.List;

public interface UbicacionRepository {
    Ubicacion crear(Ubicacion ubicacion);
    Ubicacion recuperar(Long ubicacionId);
    List<Ubicacion> recuperarTodos();
    void actualizar(Ubicacion ubicacion);
    void eliminar(Long ubicacionId);
    List<Medium> mediumsSinEspiritusEn(Long ubicacionId);
    List<Espiritu> espiritusEn(Long ubicacionId);
    Ubicacion santuarioMasCorrupto();
    Medium mediumConMasDemoniosEn(Long ubicacionId);
    int cantDemoniosEn(Long ubicacionId);
    int cantDemoniosLibresEn(Long ubicacionId);
    List<Ubicacion> ubicacionesSobrecargadas(int umbral);
    Boolean estanConectadas(Long idOrigen, Long idDestino);
    List<Ubicacion> caminoMasCorto(Long idOrigen, Long idDestino);
    List<Ubicacion> caminoMasRentable(Long idOrigen, Long idDestino);
    Integer obtenerCostoManaEntre(Long idOrigen, Long idDestino);
    Ubicacion ubicacionConCoordenada(GeoJsonPoint punto);
}
