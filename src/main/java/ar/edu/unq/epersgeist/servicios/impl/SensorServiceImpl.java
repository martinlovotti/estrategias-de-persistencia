package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.ReporteSensor;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.SensorRepository;
import ar.edu.unq.epersgeist.servicios.SensorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SensorServiceImpl implements SensorService {
    private final SensorRepository sensorRepository;

    public SensorServiceImpl (SensorRepository sensorRepository) {
        this.sensorRepository = sensorRepository;
    }

    public void transformarMediciones() {
        System.out.println("SERVICE: Solicitando estandarización de mediciones...");
        sensorRepository.transformarMediciones();
        System.out.println("SERVICE: Proceso de estandarización finalizado.");
    }

    public List<ReporteSensor> generarReportes() {
        return sensorRepository.generarReportes();
    }

    public Long cantidadDeDocumentos(String collectionName){
        return sensorRepository.cantidadDeDocumentos(collectionName);
    }
}
