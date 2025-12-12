package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.dto.estadistica.ReporteSantuarioMasCorruptoDTO;
import ar.edu.unq.epersgeist.servicios.EstadisticaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/estadistica")
public class EstadisticaController {
    private final EstadisticaService estadisticaService;

    public EstadisticaController(EstadisticaService e) {this.estadisticaService=e;}

    @GetMapping("/santuarioCorrupto")
    public ResponseEntity<?> estadisticaSantuarios() {
        try {
            return ResponseEntity.ok(ReporteSantuarioMasCorruptoDTO.desdeModelo(estadisticaService.santuarioCorrupto()));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "response_code", 404,
                            "description", "No se encontró información suficiente para generar el reporte"));
        }
    }
}
