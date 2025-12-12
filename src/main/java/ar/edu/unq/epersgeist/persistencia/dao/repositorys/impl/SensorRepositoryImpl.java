package ar.edu.unq.epersgeist.persistencia.dao.repositorys.impl;

import ar.edu.unq.epersgeist.modelo.ReporteSensor;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.SensorMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.SensorRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SensorRepositoryImpl implements SensorRepository {

    private final SensorMongoDAO sensorMongoDAO;

    public SensorRepositoryImpl(SensorMongoDAO sensorMongoDAO) {
        this.sensorMongoDAO = sensorMongoDAO;
    }

    public void transformarMediciones() {
        sensorMongoDAO.transformarMediciones();
    }

    public List<ReporteSensor> generarReportes() {
        return sensorMongoDAO.generarReportes();
    }

    public Long cantidadDeDocumentos(String collectionName){
        return sensorMongoDAO.obtenerCantidadDeDocumentos(collectionName);
    }
}

