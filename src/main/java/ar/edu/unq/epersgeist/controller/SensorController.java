package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.dto.sensor.ReporteSensorDTO;
import ar.edu.unq.epersgeist.servicios.SensorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/sensor")
public class SensorController {

    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    @PostMapping("/transformar")
    public ResponseEntity<?> transformarMediciones() {
        sensorService.transformarMediciones();
        return ResponseEntity.ok(Map.of(
                "response_code", 200,
                "description", "Transformaciones realizadas con éxito."
        ));
    }

    @GetMapping("/reportes")
    public ResponseEntity<?> generarReportes() {
        return ResponseEntity.ok(sensorService.generarReportes().stream()
                    .map(ReporteSensorDTO::desdeModelo)
                    .collect(Collectors.toList()));
    }
}
