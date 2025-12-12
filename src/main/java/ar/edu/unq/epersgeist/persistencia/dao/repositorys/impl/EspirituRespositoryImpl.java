package ar.edu.unq.epersgeist.persistencia.dao.repositorys.impl;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.modelo.tipoEspiritu;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.EspirituDAO;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.*;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.EspirituESDAO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituFueraDeRangoException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnMongoException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituLejanoException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.EspirituMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.EspirituMongo;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.EspirituRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EspirituRespositoryImpl implements EspirituRepository {

    private final EspirituDAO espirituDAO;
    private final EspirituMongoDAO espirituMongoDAO;
    private final EspirituESDAO espirituESDAO;

    public EspirituRespositoryImpl(EspirituDAO espirituDAO, EspirituMongoDAO MongoDAO, EspirituESDAO EspirituESDAO) {
        this.espirituDAO = espirituDAO;
        this.espirituMongoDAO = MongoDAO;
        this.espirituESDAO = EspirituESDAO;
    }

    @Override
    public Espiritu crear(Espiritu e) {
        EspirituSQL espirituSQL = EspirituSQL.crearDesde(e);
        espirituDAO.crear(espirituSQL);
        e.setId(espirituSQL.getId());
        //EspirituMongo mongo = new EspirituMongo(e.getId(), e.getCoordenada());
        //espirituMongoDAO.save(mongo);
        EspirituES espirituES = EspirituES.crearDesde(e);
        espirituESDAO.crear(espirituES);
        return e;
    }

    @Override
    public Espiritu recuperar(Long id) {
        EspirituSQL sql = espirituDAO.recuperar(id);
        EspirituES es = espirituESDAO.recuperar(id.toString());
        //EspirituMongo mongo = espirituMongoDAO.recuperar(id);
        //return espirituToModel(sql,mongo);
        return espirituESToModel(sql, es);
    }

    @Override
    public List<Espiritu> recuperarTodos() {
        List<EspirituSQL> espiritusSQL = espirituDAO.recuperarTodos();

        /**return espiritusSQL.stream()
                .map(sql -> {
                    EspirituMongo mongo = espirituMongoDAO.findById(sql.getId())
                            .orElseThrow(() -> new EspirituInexistenteEnMongoException(sql.getId()));
                    return espirituToModel(sql, mongo);
                })
                .collect(Collectors.toList());*/
        return espiritusSQL.stream()
                .map(sql -> {
                    EspirituES es = espirituESDAO.findById(String.valueOf(sql.getId()))
                            .orElseThrow(() -> new EspirituInexistenteEnBDException());
                    return espirituESToModel(sql, es); // método que combina SQL + Elastic
                })
                .collect(Collectors.toList());
    }


    @Override
    public void actualizar(Espiritu e) {
        EspirituSQL sql = new EspirituSQL(e);
        //EspirituMongo mongo = new EspirituMongo(e.getId(), e.getCoordenada());
        //espirituMongoDAO.actualizar(mongo);
        espirituDAO.actualizar(sql);
        EspirituES espirituES = EspirituES.crearDesde(e);
        espirituESDAO.actualizar(espirituES);
    }

    @Override
    public void eliminar(Long id) {
        espirituDAO.eliminar(id);
        espirituESDAO.eliminar(id.toString());
        //espirituMongoDAO.eliminar(id);
    }

    @Override
    public List<Espiritu> espiritusDemoniacos(Sort.Direction d, Integer p, Integer c) {
        List<EspirituSQL> espiritusSQL = espirituDAO.espiritusDemoniacos(d, p, c);
        return espiritusSQL.stream()
                .map(sql -> {
                    EspirituMongo mongo = espirituMongoDAO.findById(sql.getId())
                            .orElseThrow(() -> new EspirituInexistenteEnMongoException(sql.getId()));
                    return espirituToModel(sql, mongo);
                })
                .collect(Collectors.toList());
    }


    @Override
    public List<Espiritu> recuperarTodosDelMedium(Medium medium, tipoEspiritu tipo) {
        MediumSQL mediumSQL = new MediumSQL(medium);
        List<EspirituSQL> espiritusSQL = espirituDAO.recuperarTodosDelMedium(mediumSQL, tipo);

        return espiritusSQL.stream()
                .map(sql -> {
                    EspirituMongo mongo = espirituMongoDAO.findById(sql.getId())
                            .orElseThrow(() -> new EspirituInexistenteEnMongoException(sql.getId()));
                    return espirituToModel(sql, mongo);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void dominar(Long espirituDominanteId, Long espirituADominarId) {
        Espiritu dominante = recuperar(espirituDominanteId);
        Espiritu aDominar = recuperar(espirituADominarId);

        espirituMongoDAO.estaEnRangoDeDistancia(dominante.getCoordenada(), aDominar.getId())
                .orElseThrow(() -> new EspirituFueraDeRangoException());

        dominante.dominar(aDominar);

        actualizar(dominante);
        actualizar(aDominar);
    }

    @Override
    public Espiritu espirituEnRangoDe(Long id, double lon, double lat, double distanciaEnMts){
        EspirituMongo mongo = espirituMongoDAO.EspirituEnRangoDe(id, lon, lat, distanciaEnMts)
                .orElseThrow(() -> new EspirituLejanoException(id, distanciaEnMts));
        EspirituSQL sql = espirituDAO.recuperar(mongo.getId());
        return espirituToModel(sql, mongo);
    }

    //EspirituES to model
    private Espiritu espirituESToModel(EspirituSQL espirituSQL, EspirituES espirituES){
        Espiritu e = new Espiritu();
        // Datos base desde SQL
        e.setId(espirituSQL.getId());
        e.setNombre(espirituSQL.getNombre());
        e.setMedium(espirituSQL.getMedium() == null ? null : mediumSqlToModel(espirituSQL.getMedium()));
        e.setTipo(espirituSQL.getTipo());
        e.setNivelDeConexion(espirituSQL.getNivelDeConexion());
        e.setUbicacion(ubicacionSqlToModel(espirituSQL.getUbicacion()));

        if (espirituSQL.getDominador() != null) {
            e.setDominador(espirituSimplificado(espirituSQL.getDominador()));
        }

        e.setDescripcion(espirituES.getDescripcion());
        // Coordenada desde Elastic (formato "lat,lon")
        if (espirituES.getCoordenada() != null) {
            String[] parts = espirituES.getCoordenada().split(",");
            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            e.setCoordenada(new GeoJsonPoint(lon, lat)); // GeoJsonPoint usa [lon, lat]
        }
        return e;
    }

    private Espiritu espirituToModel(EspirituSQL espirituSQL, EspirituMongo espirituMongo){
        Espiritu e = new Espiritu();
        e.setId(espirituSQL.getId());
        e.setNombre(espirituSQL.getNombre());
        e.setMedium(espirituSQL.getMedium() == null? null : mediumSqlToModel(espirituSQL.getMedium()));
        e.setTipo(espirituSQL.getTipo());
        e.setNivelDeConexion(espirituSQL.getNivelDeConexion());
        e.setUbicacion(ubicacionSqlToModel(espirituSQL.getUbicacion()));
        e.setCoordenada(espirituMongo.getCoordenada());
        if (espirituSQL.getDominador()!= null){
            e.setDominador(espirituSimplificado(espirituSQL.getDominador()));
        }
        return e;
    }

    private Espiritu espirituSimplificado(EspirituSQL espirituSQL){
        Espiritu e = new Espiritu();
        e.setId(espirituSQL.getId());
        e.setNombre(espirituSQL.getNombre());
        e.setTipo(espirituSQL.getTipo());
        return e;
    }

    private Medium mediumSqlToModel(MediumSQL mediumSQL){
        Medium m = new Medium();
        m.setId(mediumSQL.getId());
        m.setNombre(mediumSQL.getNombre());
        m.setMana(mediumSQL.getMana());
        m.setManaMax(mediumSQL.getManaMax());
        m.setUbicacion(ubicacionSqlToModel(mediumSQL.getUbicacion()));
        return m;
    }

    private Ubicacion ubicacionSqlToModel(UbicacionSQL ubicacionSQL){
        Ubicacion u = new Ubicacion();
        u.setId(ubicacionSQL.getId());
        u.setNombre(ubicacionSQL.getNombre());
        u.setTipo(ubicacionSQL.getTipo());
        u.setEnergia(ubicacionSQL.getEnergia());
        return u;
    }

}
