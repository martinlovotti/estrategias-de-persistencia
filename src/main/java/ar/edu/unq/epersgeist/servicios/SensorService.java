package ar.edu.unq.epersgeist.servicios;

import ar.edu.unq.epersgeist.modelo.ReporteSensor;

import java.util.List;

public interface SensorService {
    void transformarMediciones();
    List<ReporteSensor>generarReportes();
    Long cantidadDeDocumentos(String collectionName);
}
