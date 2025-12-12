package ar.edu.unq.epersgeist.persistencia.dao.repositorys.impl;

import ar.edu.unq.epersgeist.modelo.ConexionPsionica;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.UbicacionDAO;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.*;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.UbicacionESDAO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionesNoConectadasException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.UbicacionMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.UbicacionMongo;
import ar.edu.unq.epersgeist.persistencia.dao.neo.UbicacionNeo4JDAO;
import ar.edu.unq.epersgeist.persistencia.dao.neo.entity.ConexionPsionicaNeo4J;
import ar.edu.unq.epersgeist.persistencia.dao.neo.entity.UbicacionNeo4J;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.UbicacionRepository;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class UbicacionRepositoryImpl implements UbicacionRepository {

    private final UbicacionDAO ubicacionDAO;
    private final UbicacionNeo4JDAO ubicacionNeo;
    private final UbicacionMongoDAO ubicacionMongo;
    private final UbicacionESDAO ubicacionES;

    public UbicacionRepositoryImpl(UbicacionDAO ubicacionDAO, UbicacionNeo4JDAO ubicacionNeo, UbicacionMongoDAO ubicacionMongo, UbicacionESDAO ubicacionES) {
        this.ubicacionDAO = ubicacionDAO;
        this.ubicacionNeo = ubicacionNeo;
        this.ubicacionMongo = ubicacionMongo;
        this.ubicacionES = ubicacionES;
    }

    @Override
    public Ubicacion crear(Ubicacion ubi) {
        UbicacionSQL ubicacionsql = UbicacionSQL.crear(ubi);
        ubicacionDAO.crear(ubicacionsql);
        ubi.setId(ubicacionsql.getId());
        UbicacionNeo4J ubicacionNeo4J = new UbicacionNeo4J(ubi);
        ubicacionNeo.crear(ubicacionNeo4J);
        UbicacionMongo ubiMongo = new UbicacionMongo(ubi);
        ubicacionMongo.save(ubiMongo);
        UbicacionES ubiES = UbicacionES.crearDesde(ubi);
        ubicacionES.crear(ubiES);
        return ubi;
    }

    @Override
    public Ubicacion recuperar(Long uId) {
        UbicacionSQL ubicacionsql = ubicacionDAO.recuperar(uId);
        UbicacionNeo4J ubicacionNeo4J = ubicacionNeo.recuperar(uId);
        UbicacionMongo ubiMongo = ubicacionMongo.findById(uId)
                .orElseThrow(UbicacionInexistenteEnBDException::new);
        UbicacionES ubiES = ubicacionES.recuperar(uId.toString());
        return ubicacionToModel(ubicacionsql,ubicacionNeo4J,ubiMongo,ubiES);
    }

    @Override
    public List<Ubicacion> recuperarTodos() {
        List<UbicacionSQL> ubicacionSQL = ubicacionDAO.recuperarTodos();
        return ubicacionSQL.stream()
                .map(sql -> {
                    UbicacionNeo4J ubiNeo = ubicacionNeo.recuperar(sql.getId());
                    UbicacionMongo ubiMongo = ubicacionMongo.findById(sql.getId())
                            .orElseThrow(UbicacionInexistenteEnBDException::new);
                    UbicacionES ubiES = ubicacionES.recuperar(String.valueOf(sql.getId()));

                    return ubicacionToModel(sql, ubiNeo, ubiMongo,ubiES);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void actualizar(Ubicacion ubi) {
        UbicacionSQL sql = new UbicacionSQL(ubi);
        UbicacionNeo4J neo = new UbicacionNeo4J(ubi);
        UbicacionMongo mongo = new UbicacionMongo(ubi);
        UbicacionES ubiES = UbicacionES.crearDesde(ubi);
        ubicacionDAO.actualizar(sql);
        ubicacionNeo.actualizar(neo);
        ubicacionMongo.save(mongo);
        ubicacionES.actualizar(ubiES);
    }

    @Override
    public void eliminar(Long ubiId) {
        ubicacionDAO.eliminar(ubiId);
        ubicacionNeo.eliminar(ubiId);
        ubicacionMongo.deleteById(ubiId);
        ubicacionES.eliminar(ubiId.toString());
    }

    @Override
    public List<Medium> mediumsSinEspiritusEn(Long ubicacionId) {
        List<MediumSQL> mediumsSQL = ubicacionDAO.mediumsSinEspiritusEn(ubicacionId);
        return mediumsSQL.stream()
                .map(this::mediumSqlToModel)
                .collect(Collectors.toList());
    }

    @Override
    public List<Espiritu> espiritusEn(Long ubicacionId) {
        List<EspirituSQL> espiritusSQL = ubicacionDAO.espiritusEn(ubicacionId);
        return espiritusSQL.stream()
                .map(this::espirituSqlToModel)
                .collect(Collectors.toList());
    }

    @Override
    public Ubicacion santuarioMasCorrupto() {
        UbicacionSQL sql = ubicacionDAO.santuarioMasCorrupto();
        UbicacionMongo mongo = ubicacionMongo.findById(sql.getId())
                .orElseThrow(UbicacionInexistenteEnBDException::new);
        UbicacionNeo4J neo = ubicacionNeo.recuperar(sql.getId());
        UbicacionES ubiES = ubicacionES.recuperar(String.valueOf(sql.getId()));
        return ubicacionToModel(sql,neo,mongo,ubiES);
    }

    @Override
    public Medium mediumConMasDemoniosEn(Long ubicacionId) {
        MediumSQL mediumSQL = ubicacionDAO.mediumConMasDemoniosEn(ubicacionId);
        return mediumSqlToModel(mediumSQL);
    }

    @Override
    public int cantDemoniosEn(Long ubicacionId) {
        return ubicacionDAO.cantDemoniosEn(ubicacionId);
    }

    @Override
    public int cantDemoniosLibresEn(Long ubicacionId) {
        return ubicacionDAO.cantDemoniosLibresEn(ubicacionId);
    }

    @Override
    public List<Ubicacion> ubicacionesSobrecargadas(int umbral) {
        List<Ubicacion> resultado = new ArrayList<>();
        List<UbicacionSQL> ubicacionesSQL = ubicacionDAO.ubicacionesSobrecargadas(umbral);

        for (UbicacionSQL sql : ubicacionesSQL) {
            UbicacionNeo4J ubiNeo = ubicacionNeo.recuperar(sql.getId());
            UbicacionMongo ubiMongo = ubicacionMongo.findById(sql.getId())
                    .orElseThrow(UbicacionInexistenteEnBDException::new);
            UbicacionES ubiES = ubicacionES.recuperar(String.valueOf(sql.getId()));
            resultado.add(ubicacionToModel(sql,ubiNeo,ubiMongo,ubiES)); //Construyo la ubicacion con sql, neo, mongo y ES
        }
        return resultado;
    }

    @Override
    public Boolean estanConectadas(Long idOrigen, Long idDestino) {
        ubicacionNeo.findById(idOrigen).
                orElseThrow(UbicacionInexistenteEnBDException::new);
        ubicacionNeo.findById(idDestino).
                orElseThrow(UbicacionInexistenteEnBDException::new);
        return ubicacionNeo.estanConectadas(idOrigen, idDestino);
    }


    @Override
    public List<Ubicacion> caminoMasCorto(Long idOrigen, Long idDestino) {
        List<UbicacionNeo4J> caminoNeo4j = ubicacionNeo.caminoMasCorto(idOrigen, idDestino);
        if (caminoNeo4j.isEmpty()) {
            throw new UbicacionesNoConectadasException(idOrigen, idDestino);
        }

        return caminoNeo4j.stream()
                .map(neo -> {
                    UbicacionSQL sql = ubicacionDAO.recuperar(neo.getId());
                    UbicacionMongo mongo = ubicacionMongo.findById(neo.getId())
                            .orElseThrow(UbicacionInexistenteEnBDException::new);
                    UbicacionES ubiES = ubicacionES.recuperar(String.valueOf(neo.getId()));

                    return ubicacionToModel(sql, neo, mongo,ubiES);
                })
                .collect(Collectors.toList());
    }


    @Override
    public List<Ubicacion> caminoMasRentable(Long idOrigen, Long idDestino) {
        List<UbicacionNeo4J> caminoNeo4j = ubicacionNeo.caminoMasRentable(idOrigen, idDestino);
        if (caminoNeo4j.isEmpty()) {
            throw new UbicacionesNoConectadasException(idOrigen, idDestino);
        }

        return caminoNeo4j.stream()
                .map(neo -> {
                    UbicacionSQL sql = ubicacionDAO.recuperar(neo.getId());
                    UbicacionMongo mongo = ubicacionMongo.findById(neo.getId())
                            .orElseThrow(UbicacionInexistenteEnBDException::new);
                    UbicacionES ubiES = ubicacionES.recuperar(String.valueOf(neo.getId()));

                    return ubicacionToModel(sql, neo, mongo, ubiES);
                })
                .collect(Collectors.toList());
    }


    @Override
    public Integer obtenerCostoManaEntre(Long idOrigen, Long idDestino){
        return ubicacionNeo.obtenerCostoManaEntre(idOrigen, idDestino);
    }

    @Override
    public Ubicacion ubicacionConCoordenada(GeoJsonPoint punto){
        UbicacionMongo ubiMongo = ubicacionMongo.ubicacionConCoordenada(punto);
        UbicacionSQL ubiSQL = ubicacionDAO.recuperar(ubiMongo.getId());
        UbicacionNeo4J ubiNeo = ubicacionNeo.recuperar(ubiMongo.getId());
        UbicacionES ubiES = ubicacionES.recuperar(String.valueOf(ubiMongo.getId()));
        return ubicacionToModel(ubiSQL,ubiNeo,ubiMongo,ubiES);
    }

    private Ubicacion ubicacionToModel(UbicacionSQL ubiSql, UbicacionNeo4J ubiNeo, UbicacionMongo ubiMongo, UbicacionES ubiES){
        Ubicacion u = new Ubicacion();
        u.setId(ubiSql.getId());
        u.setNombre(ubiSql.getNombre());
        u.setTipo(ubiSql.getTipo());
        u.setEnergia(ubiSql.getEnergia());
        u.setConexiones(mapearConexiones(ubiNeo.getConexiones(),ubiSql));
        u.setArea(ubiMongo.getArea());
        u.setDescripcion(ubiES.getDescripcion());
        return u;
    }

    private Set<ConexionPsionica> mapearConexiones(Set<ConexionPsionicaNeo4J> conexiones, UbicacionSQL ubiSql){
        return conexiones.stream()
                .filter(conexionNeo4j -> !conexionNeo4j.getDestino().getId().equals(ubiSql.getId()))
                .map(conexionNeo4j -> {
                    Ubicacion u = new Ubicacion();
                    u.setId(conexionNeo4j.getDestino().getId());
                    u.setNombre(conexionNeo4j.getDestino().getNombre());
                    ConexionPsionica conexion = new ConexionPsionica(u, conexionNeo4j.getCostoMana());
                    conexion.setId(conexionNeo4j.getId());
                    return conexion;
                })
                .collect(Collectors.toSet());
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

    private Espiritu espirituSqlToModel(EspirituSQL espirituSQL){
        Espiritu e = new Espiritu();
        e.setId(espirituSQL.getId());
        e.setTipo(espirituSQL.getTipo());
        e.setNivelDeConexion(espirituSQL.getNivelDeConexion());
        e.setNombre(espirituSQL.getNombre());
        e.setUbicacion(ubicacionSqlToModel(espirituSQL.getUbicacion()));
        e.setMedium(espirituSQL.getMedium() == null? null : mediumSqlToModel(espirituSQL.getMedium()));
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

    private Ubicacion ubicacionSqlToModel(UbicacionSQL ubicacionSQL){
        Ubicacion u = new Ubicacion();
        u.setId(ubicacionSQL.getId());
        u.setNombre(ubicacionSQL.getNombre());
        u.setTipo(ubicacionSQL.getTipo());
        u.setEnergia(ubicacionSQL.getEnergia());
        return u;
    }
}
