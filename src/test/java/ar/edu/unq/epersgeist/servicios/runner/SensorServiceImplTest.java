package ar.edu.unq.epersgeist.servicios.runner;

import ar.edu.unq.epersgeist.modelo.ReporteSensor;
import ar.edu.unq.epersgeist.servicios.SensorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class SensorServiceImplTest {
    @Autowired
    private SensorService sensorService;


    @Test
    void testTransformarMediciones() {
        assertEquals(200, sensorService.cantidadDeDocumentos("epersgeist_unnormalized"));

        sensorService.transformarMediciones();

        assertEquals(200, sensorService.cantidadDeDocumentos("epersgeist_unnormalized"));
        assertEquals(200, sensorService.cantidadDeDocumentos("epersgeist_normalized"));
    }

    @Test
    void testReportesSensor() {
        var reportes = sensorService.generarReportes().stream().sorted(Comparator.comparing(ReporteSensor::getTipo)).toList();

        assertEquals(4, reportes.size());
        assertEquals("presion", reportes.getFirst().getTipo());
        assertEquals("proximidad", reportes.get(1).getTipo());
        assertEquals("sonido", reportes.get(2).getTipo());
        assertEquals("temperatura", reportes.getLast().getTipo());
    }
}
