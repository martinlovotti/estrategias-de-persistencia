package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.persistencia.dao.elastic.EspirituESDAO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.UbicacionESDAO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;
import ar.edu.unq.epersgeist.servicios.BusquedaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BusquedaServiceImpl implements BusquedaService {

    private final EspirituESDAO espirituDAO;
    private final UbicacionESDAO ubicacionDAO;

    @Override
    public void deleteAll(){
        espirituDAO.deleteAll();
        ubicacionDAO.deleteAll();
    }

    //SECCIÓN ESPÍRITUS
    @Override
    public EspirituES crear(EspirituES e){return espirituDAO.crear(e);}

    @Override
    public void eliminar(String id){ espirituDAO.eliminar(id);}

    @Override
    public EspirituES actualizar(EspirituES e){ return espirituDAO.actualizar(e);}

    @Override
    public EspirituES recuperar(String id){ return espirituDAO.recuperar(id);}

    @Override
    public List<EspirituES> recuperarTodos(){return espirituDAO.recuperarTodos();}

    @Override
    public List<EspirituES> buscarEspirituSimpatia(String nombreMedium) {
        return mapEspiritus(espirituDAO.buscarSimpatiaOnomastica(nombreMedium));
    }

    public List<EspirituES> buscarEspirituFuzzy(String texto) {
        return mapEspiritus(espirituDAO.buscarDescripcionFuzzy(texto));
    }

    public List<EspirituES> buscarEspirituExacto(String texto) {
        return mapEspiritus(espirituDAO.buscarDescripcionExacta(texto));
    }

    public List<EspirituES> buscarEspirituFrase(String frase) {
        return mapEspiritus(espirituDAO.buscarFraseExacta(frase));
    }

    public List<EspirituES> buscarEspirituEstricto(String t1, String t2) {
        return mapEspiritus(espirituDAO.buscarDescripcionEstricta(t1, t2));
    }

    public List<EspirituES> buscarEspirituFlexible(String t1, String t2) {
        return mapEspiritus(espirituDAO.buscarDescripcionFlexible(t1, t2));
    }

    public List<EspirituES> buscarEspirituSemantico(String concepto) {
        return mapEspiritus(espirituDAO.busquedaSemantica(concepto));
    }

    public List<EspirituES> buscarEspirituHibrido(String busqueda) {
        return mapEspiritus(espirituDAO.busquedaHibrida(busqueda));
    }

    public List<EspirituES> buscarEspirituHibridoPorTipo(String tipo, String desc) {
        return mapEspiritus(espirituDAO.busquedaHibridaPorTipo(tipo, desc));
    }

    public List<EspirituES> buscarEspiritusSimilares(String id) {
        return mapEspiritus(espirituDAO.buscarSimilares(id));
    }

    //SECCIÓN UBICACIONES

    @Override
    public UbicacionES crearU(UbicacionES u) {
        return ubicacionDAO.crear(u);
    }

    @Override
    public void eliminarU(String id) {
        ubicacionDAO.eliminar(id);
    }

    @Override
    public UbicacionES actualizarU(UbicacionES u) {
        return ubicacionDAO.actualizar(u);
    }

    @Override
    public UbicacionES recuperarU(String id) {
        return ubicacionDAO.recuperar(id);
    }

    @Override
    public List<UbicacionES> recuperarTodas() {
        return ubicacionDAO.recuperarTodos();
    }


    public List<UbicacionES> buscarUbicacionFuzzy(String texto) {
        return mapUbicaciones(ubicacionDAO.buscarDescripcionFuzzy(texto));
    }

    public List<UbicacionES> buscarUbicacionExacta(String texto) {
        return mapUbicaciones(ubicacionDAO.buscarDescripcionExacta(texto));
    }

    public List<UbicacionES> buscarUbicacionFrase(String frase) {
        return mapUbicaciones(ubicacionDAO.buscarFraseExacta(frase));
    }

    public List<UbicacionES> buscarUbicacionEstricta(String t1, String t2) {
        return mapUbicaciones(ubicacionDAO.buscarDescripcionEstricta(t1, t2));
    }

    public List<UbicacionES> buscarUbicacionFlexible(String t1, String t2) {
        return mapUbicaciones(ubicacionDAO.buscarDescripcionFlexible(t1, t2));
    }

    public List<UbicacionES> buscarUbicacionSemantico(String concepto) {
        return mapUbicaciones(ubicacionDAO.busquedaSemantica(concepto));
    }

    public List<UbicacionES> buscarUbicacionHibrido(String busqueda) {
        return mapUbicaciones(ubicacionDAO.busquedaHibrida(busqueda));
    }

    public List<UbicacionES> buscarUbicacionHibridoPorTipo(String tipo, String desc) {
        return mapUbicaciones(ubicacionDAO.busquedaHibridaPorTipo(tipo, desc));
    }

    public List<UbicacionES> buscarUbicacionesSimilares(String id) {
        return mapUbicaciones(ubicacionDAO.buscarSimilares(id));
    }

    //Mappers de SearchHits
    //Extrae la entidad y le inyecta el Score de relevancia.
    private List<EspirituES> mapEspiritus(SearchHits<EspirituES> hits) {
        return hits.stream()
                .map(hit -> {
                    EspirituES entidad = hit.getContent();
                    entidad.setScoreDeBusqueda(hit.getScore()); // ¡Aquí guardamos el puntaje!
                    return entidad;
                })
                .collect(Collectors.toList());
    }

    private List<UbicacionES> mapUbicaciones(SearchHits<UbicacionES> hits) {
        return hits.stream()
                .map(hit -> {
                    UbicacionES entidad = hit.getContent();
                    entidad.setScoreDeBusqueda(hit.getScore()); // ¡Aquí guardamos el puntaje!
                    return entidad;
                })
                .collect(Collectors.toList());
    }
}