package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.modelo.ReporteSensor;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SensorMongoDAO {

    private final MongoTemplate mongoTemplate;

    public SensorMongoDAO(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    private static final String ADD_FIELDS_STAGE_JSON = """
        {"$addFields": {
                "valor": {
                    "$switch": {
                        "branches": [
                            { "case": { "$and": [ { "$eq": ["$tipo", "proximidad"] }, { "$eq": ["$unidad", "millas"] } ]}, "then": { "$multiply": ["$valor", 1609.34449789] } },
                            { "case": { "$and": [ { "$eq": ["$tipo", "proximidad"] }, { "$eq": ["$unidad", "kilometros"] } ]}, "then": { "$multiply": ["$valor", 1000] } },
                            { "case": { "$and": [ { "$eq": ["$tipo", "proximidad"] }, { "$eq": ["$unidad", "pies"] } ]}, "then": { "$divide": ["$valor", 3.28084] } },
                            { "case": { "$and": [ { "$eq": ["$tipo", "temperatura"] }, { "$eq": ["$unidad", "F"] } ]}, "then": { "$multiply": [{ "$subtract": ["$valor", 32] }, 0.5555555555555556] } },
                            { "case": { "$and": [ { "$eq": ["$tipo", "temperatura"] }, { "$eq": ["$unidad", "K"] } ]}, "then": { "$subtract": ["$valor", 273.15] } },
                            { "case": { "$and": [ { "$eq": ["$tipo", "presion"] }, { "$eq": ["$unidad", "atm"] } ]}, "then": { "$multiply": ["$valor", 1013.25] } },
                            { "case": { "$and": [ { "$eq": ["$tipo", "presion"] }, { "$eq": ["$unidad", "mmHg"] } ]}, "then": { "$multiply": ["$valor", 1.33322] } },
                            { "case": { "$and": [ { "$eq": ["$tipo", "sonido"] }, { "$eq": ["$unidad", "sones"] } ]},
                              "then": {
                                "$cond": {
                                  "if": { "$gt": ["$valor", 0] },
                                  "then": { "$add": [ 40, { "$multiply": [ 10, { "$divide": [ { "$log10": "$valor" }, { "$log10": 2 } ] } ] } ] },
                                  "else": 0
                                }
                              }
                            }
                        ],
                        "default": "$valor"
                    }
                },
                "unidad": {
                    "$switch": {
                        "branches": [
                            { "case": { "$eq": ["$tipo", "proximidad"] }, "then": "metros" },
                            { "case": { "$eq": ["$tipo", "temperatura"] }, "then": "C" },
                            { "case": { "$eq": ["$tipo", "presion"] }, "then": "hPa" },
                            { "case": { "$eq": ["$tipo", "sonido"] }, "then": "dB" }
                        ],
                        "default": "$unidad"
                    }
                }
            }
        }
        """;

    public void transformarMediciones() {
        AggregationOperation addFieldsOperation = context -> Document.parse(ADD_FIELDS_STAGE_JSON);
        AggregationOperation outOperation = Aggregation.out("epersgeist_normalized");

        Aggregation pipeline = Aggregation.newAggregation(
                addFieldsOperation,
                outOperation
        );
        mongoTemplate.aggregate(pipeline, "epersgeist_unnormalized", Object.class);
    }

    public List<ReporteSensor> generarReportes() {
        GroupOperation groupStage = Aggregation.group("tipo", "unidad")
                .avg("valor").as("promedio")
                .min("valor").as("minimo")
                .max("valor").as("maximo")
                .count().as("cantidadDeReportes");

        ProjectionOperation projectStage = Aggregation.project()
                .and("_id.tipo").as("tipo")
                .and("_id.unidad").as("unidad")
                .and("promedio").as("promedio")
                .and("minimo").as("minimo")
                .and("maximo").as("maximo")
                .and("cantidadDeReportes").as("cantidadDeReportes")
                .andExclude("_id");

        Aggregation aggregation = Aggregation.newAggregation(groupStage, projectStage);

        return mongoTemplate.aggregate(
                aggregation,
                "epersgeist_normalized",
                ReporteSensor.class
                ).getMappedResults();
    }

    public Long obtenerCantidadDeDocumentos(String collectionName) {
        Query query = new Query();
        return mongoTemplate.count(query, collectionName);
    }
}
