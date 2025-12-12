package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.UbicacionRepository;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Transactional
public class UbicacionServiceImpl implements UbicacionService {
    private final UbicacionRepository ubicacionRepository;

    public UbicacionServiceImpl (UbicacionRepository ubicacionRepository) {this.ubicacionRepository = ubicacionRepository;}

    @Override
    public Ubicacion crear(Ubicacion ubi) {
        return ubicacionRepository.crear(ubi);
    }

    @Override
    public Ubicacion recuperar(Long ubid) {
        return ubicacionRepository.recuperar(ubid);
    }

    @Override
    public List<Ubicacion> recuperarTodos() {
        return ubicacionRepository.recuperarTodos();
    }

    @Override
    public List<Medium> mediumsSinEspiritusEn(Long ubicacionId) {
        return ubicacionRepository.mediumsSinEspiritusEn(ubicacionId);
    }

    @Override
    public List<Espiritu> espiritusEn(Long ubicacionId) {
        return ubicacionRepository.espiritusEn(ubicacionId);
    }

    @Override
    public void actualizar(Ubicacion ubi) {
        ubicacionRepository.actualizar(ubi);
    }

    @Override
    public void eliminar(Long ubiId) {
        ubicacionRepository.eliminar(ubiId);
    }

    @Override
    public List<Ubicacion> ubicacionesSobrecargadas(int umbral) {
        return ubicacionRepository.ubicacionesSobrecargadas(umbral);
    }

    @Override
    public void conectar(Long idOrigen, Long idDestino, Long costo) {
        Ubicacion origen = ubicacionRepository.recuperar(idOrigen);
        Ubicacion destino = ubicacionRepository.recuperar(idDestino);

        origen.conectar(destino, costo);

        ubicacionRepository.actualizar(origen);
    }

    @Override
    public Boolean estanConectadas(Long idOrigen, Long idDestino) {
        return ubicacionRepository.estanConectadas(idOrigen, idDestino);
    }

    @Override
    public List<Ubicacion> caminoMasCorto(Long idOrigen, Long idDestino) {
        return ubicacionRepository.caminoMasCorto(idOrigen,idDestino);
    }

    @Override
    public List<Ubicacion> caminoMasRentable(Long idOrigen, Long idDestino) {
        return ubicacionRepository.caminoMasRentable(idOrigen,idDestino);
    }
}
