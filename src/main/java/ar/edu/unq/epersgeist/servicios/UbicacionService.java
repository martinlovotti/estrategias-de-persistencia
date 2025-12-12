package ar.edu.unq.epersgeist.servicios;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;

import java.util.List;

public interface UbicacionService {
    Ubicacion crear(Ubicacion ubi);
    Ubicacion recuperar(Long ubid);
    List<Ubicacion> recuperarTodos();
    List<Medium> mediumsSinEspiritusEn(Long ubicacionId);
    List<Espiritu> espiritusEn(Long ubicacionId);
    void actualizar(Ubicacion ubi);
    void eliminar(Long ubiId);
    List<Ubicacion> ubicacionesSobrecargadas(int umbral);
    void conectar(Long idOrigen, Long idDestino, Long costo);
    Boolean estanConectadas(Long idOrigen, Long idDestino);
    List<Ubicacion> caminoMasCorto(Long idOrigen, Long idDestino);
    List<Ubicacion> caminoMasRentable(Long idOrigen, Long idDestino);
}
