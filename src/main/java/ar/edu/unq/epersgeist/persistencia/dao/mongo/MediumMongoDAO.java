package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.MediumMongo;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface MediumMongoDAO extends MongoRepository<MediumMongo, Long> {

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
    Optional<MediumMongo> mediumEnRangoDe(Long id, double lon, double lat, double distanciaEnMts);
}
