package ar.edu.unq.epersgeist.persistencia.dao.repositorys.impl;

import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.MediumDAO;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.MediumSQL;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.UbicacionSQL;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.EventoLogDAO;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.MediumInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.MediumLejanoException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.MediumMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.MediumMongo;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.MediumRespository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MediumRepositoryImpl implements MediumRespository {

    private final MediumDAO mediumDAO;
    private final MediumMongoDAO mediumMongoDAO;
    private final EventoLogDAO eventoLogDAO;


    @Override
    public Medium crear(Medium m) {
        MediumSQL mediumSQL = new MediumSQL(m);
        mediumDAO.crear(mediumSQL);
        m.setId(mediumSQL.getId());
        MediumMongo mongo = new MediumMongo(m.getId(),m.getCoordenada());
        mediumMongoDAO.save(mongo);
        return m;
    }

    @Override
    public Medium recuperar(Long mediumId) {
        MediumSQL sql = mediumDAO.recuperar(mediumId);
        MediumMongo mongo = mediumMongoDAO.findById(mediumId)
                .orElseThrow(UbicacionInexistenteEnBDException::new);
        return mediumToModel(sql, mongo);
    }

    @Override
    public List<Medium> recuperarTodos() {
        List<MediumSQL> mediumSQL = mediumDAO.recuperarTodos();
        return mediumSQL.stream()
                .map(sql -> {
                    MediumMongo mongo = mediumMongoDAO.findById(sql.getId())
                            .orElseThrow(MediumInexistenteEnBDException::new);
                    return mediumToModel(sql, mongo);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void actualizar(Medium m) {
        MediumSQL sql = new MediumSQL(m);
        MediumMongo mongo = new MediumMongo(m.getId(),m.getCoordenada());
        mediumDAO.actualizar(sql);
        mediumMongoDAO.save(mongo);
    }

    @Override
    public void eliminar(Medium m) {
        MediumSQL sql = new MediumSQL(m);
        mediumDAO.eliminar(sql);
        mediumMongoDAO.deleteById(m.getId());
    }

    @Override
    public Medium mediumEnRangoDe(Long id, double lon, double lat, double distanciaEnMts) {
        MediumMongo mongo = mediumMongoDAO.mediumEnRangoDe(id, lon, lat, distanciaEnMts)
                .orElseThrow(() -> new MediumLejanoException(id, distanciaEnMts));
        MediumSQL sql = mediumDAO.recuperar(mongo.getId());
        return mediumToModel(sql,mongo);

    }

    private Medium mediumToModel(MediumSQL mediumSQL, MediumMongo mediumMongo){
        Medium m = new Medium();
        m.setId(mediumSQL.getId());
        m.setNombre(mediumSQL.getNombre());
        m.setMana(mediumSQL.getMana());
        m.setManaMax(mediumSQL.getManaMax());
        m.setUbicacion(ubicacionSqlToModel(mediumSQL.getUbicacion()));
        m.setCoordenada(mediumMongo.getCoordenada());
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

