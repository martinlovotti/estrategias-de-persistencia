package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.persistencia.dao.mongo.entity.UbicacionMongo;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface UbicacionMongoDAO extends MongoRepository<UbicacionMongo, Long> {

    @Query("{ 'area': { $geoIntersects: { $geometry: ?0 } } }")
    UbicacionMongo ubicacionConCoordenada(GeoJsonPoint punto);

}
