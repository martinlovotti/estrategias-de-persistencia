package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoEncontradoException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnMongoException;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.EspirituMongo;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.awt.*;
import java.util.List;
import java.util.Optional;

public interface EspirituMongoDAO extends MongoRepository<EspirituMongo, Long> {

    default EspirituMongo crear(EspirituMongo e){
        return save(e);
    }

    default  EspirituMongo recuperar(long id){
        return findById(id)
                .orElseThrow(() -> new EspirituInexistenteEnMongoException(id));
    }

    default EspirituMongo actualizar(EspirituMongo e) {
        if (!existsById(e.getId())) {
            throw new EspirituNoEncontradoException();
        }
        return save(e);
    }

    default void eliminar(Long id) {
        if (!existsById(id)) {
            throw new EspirituNoEncontradoException();
        }
        deleteById(id);
    }

    default List<EspirituMongo> recuperarTodos() {
        return findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    @Aggregation(pipeline = {
            "{'$geoNear': {" +
                    "'near': {'type': 'Point', 'coordinates': [?1, ?2]}," +
                    "'distanceField': 'distanciaCalculada'," +
                    "'maxDistance': ?3," +
                    "'spherical': true" +
                    "}}",
            "{'$match': {'_id': ?0}}",
            "{'$limit': 1}"
    })
    Optional<EspirituMongo> EspirituEnRangoDe(Long id, double lon, double lat, double distanciaEnMts);

    @Query("{ 'coordenada': { $near: { $geometry: ?0, $minDistance: 2000, $maxDistance: 5000 } }, '_id': ?1 }")
    Optional<EspirituMongo> estaEnRangoDeDistancia(GeoJsonPoint origen, Long idDelOtro);
}
