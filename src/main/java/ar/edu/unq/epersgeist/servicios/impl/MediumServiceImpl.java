package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.EventoLogDAO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EventoLog;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionLejanaException;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.EspirituRepository;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.MediumRespository;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.UbicacionRepository;
import ar.edu.unq.epersgeist.servicios.MediumService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
@Transactional
public class MediumServiceImpl implements MediumService {

    private final MediumRespository mediumRespository;
    private final EspirituRepository espirituRepository;
    private final UbicacionRepository ubicacionRepository;
    private final EventoLogDAO eventoLogDAO;



    @Override
    public Medium crear(Medium medium) {
        return mediumRespository.crear(medium);
    }

    @Override
    public Medium recuperar(Long mediumId) {
            return mediumRespository.recuperar(mediumId);
    }

    @Override
    public List<Medium> recuperarTodos() {
            return mediumRespository.recuperarTodos();
    }

    @Override
    public void actualizar(Medium medium) {
        mediumRespository.actualizar(medium);
    }

    @Override
    public void eliminar(Medium medium) {
        mediumRespository.eliminar(medium);
    }

    @Override
    public void descansar(Long mediumId) {
            Medium medium = mediumRespository.recuperar(mediumId);
            List<Espiritu> espiritusRecuperados = espirituRepository.recuperarTodosDelMedium(medium, null);

            medium.descansar(espiritusRecuperados);

        mediumRespository.actualizar(medium);
            espiritusRecuperados.forEach(espirituRepository::actualizar);

    }

    @Override
    public void exorcizar(Long idMediumExorcista, Long idMediumAExorcizar) {
        Medium exorcista = mediumRespository.recuperar(idMediumExorcista);
        Medium poseido = mediumRespository.recuperar(idMediumAExorcizar);
        List<Espiritu> angeles = espirituRepository.recuperarTodosDelMedium(exorcista, tipoEspiritu.ANGELICAL);
        List<Espiritu> demonios = espirituRepository.recuperarTodosDelMedium(poseido, tipoEspiritu.DEMONIACO);
        exorcista.exorcizar(angeles, demonios);

        angeles.forEach(espirituRepository::actualizar);
        demonios.forEach(espirituRepository::actualizar);

        try {
            String coordenada = exorcista.getCoordenada().getY() + "," + exorcista.getCoordenada().getX();
            EventoLog log = new EventoLog(
                    "EXORCISMO",
                    exorcista.getId().toString(),
                    exorcista.getNombre(),
                    coordenada
            );
            eventoLogDAO.save(log);
        } catch (Exception e) {
            System.err.println("Error guardando log en Elastic: " + e.getMessage());
        }
    }

    @Override
    public List<Espiritu> espiritus(Long mediumId) {
            Medium medium = mediumRespository.recuperar(mediumId);
            return espirituRepository.recuperarTodosDelMedium(medium, null);
    }

    @Override
    public Espiritu invocar(Long mediumId, Long espirituId) {
        Medium mediumRecuperado = mediumRespository.recuperar(mediumId);

        double lon = mediumRecuperado.getCoordenada().getX();
        double lat = mediumRecuperado.getCoordenada().getY();
        double distanciaMax = 50 * 1000;

        Espiritu espirituRecuperado = espirituRepository.espirituEnRangoDe(espirituId,lon,lat, distanciaMax);

        mediumRecuperado.invocar(espirituRecuperado);

        mediumRespository.actualizar(mediumRecuperado);
        espirituRepository.actualizar(espirituRecuperado);

        try {
            String coordenada = mediumRecuperado.getCoordenada().getY() + "," + mediumRecuperado.getCoordenada().getX();
            EventoLog log = new EventoLog(
                    "INVOCACION",
                    mediumRecuperado.getId().toString(),
                    mediumRecuperado.getNombre(),
                    coordenada
            );
            eventoLogDAO.save(log);
        } catch (Exception e) {
            // Si falla el log, NO rompemos el juego, solo avisamos.
            System.err.println("Error guardando log en Elastic: " + e.getMessage());
        }

        return espirituRecuperado;
    }

    @Override
    public void mover(Long mediumId, double latitud, double longitud) {
        double distanciaEnMts = 30 * 1000;
        Medium medium = mediumRespository.mediumEnRangoDe(mediumId, latitud, longitud, distanciaEnMts);
        List<Espiritu> espiritusRecuperados = espirituRepository.recuperarTodosDelMedium(medium, null);
        GeoJsonPoint punto = new GeoJsonPoint(latitud, longitud);
        Ubicacion ubicacion = ubicacionRepository.ubicacionConCoordenada(punto);


        if (!ubicacionRepository.estanConectadas(medium.getUbicacion().getId(),ubicacion.getId())){
            throw new UbicacionLejanaException(medium.getUbicacion().getId(),ubicacion.getId());
        }

        Integer costoMana = ubicacionRepository.obtenerCostoManaEntre(medium.getUbicacion().getId(), ubicacion.getId());
        medium.mover(ubicacion, punto, espiritusRecuperados);
        medium.decrementarMana(costoMana);

        espiritusRecuperados.forEach(espirituRepository::actualizar);

        if (medium.getMana()<=0){
            mediumRespository.eliminar(medium);
        }else {
            mediumRespository.actualizar(medium);
        }
    }

}
