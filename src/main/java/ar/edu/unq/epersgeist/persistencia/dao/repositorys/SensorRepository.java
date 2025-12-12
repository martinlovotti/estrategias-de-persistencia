package ar.edu.unq.epersgeist.persistencia.dao.repositorys;

import ar.edu.unq.epersgeist.modelo.ReporteSensor;

import java.util.List;

public interface SensorRepository {
    void transformarMediciones();
    List<ReporteSensor> generarReportes();
    Long cantidadDeDocumentos(String collectionName);
}
