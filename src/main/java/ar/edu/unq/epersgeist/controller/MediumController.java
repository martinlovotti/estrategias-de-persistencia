package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.dto.medium.*;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/medium")
public class MediumController {
    private final MediumService mediumService;
    private final EspirituService espirituService;
    private final UbicacionService ubicacionService;
    public MediumController (EspirituService e, UbicacionService u, MediumService m){this.espirituService = e; this.ubicacionService = u; this.mediumService = m;}

    @PostMapping
    public ResponseEntity<?> crearMedium(@RequestBody CrearMediumDTO dto) {
        Ubicacion ubicacion = ubicacionService.recuperar(dto.ubicacionId());
        Medium medium = dto.aModelo(ubicacion);
        mediumService.crear(medium);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(RecuperarMediumDTO.desdeModelo(medium));
    }

    @GetMapping
    public ResponseEntity<List<RecuperarMediumDTO>> recuperarTodosLosMedium() {
        return ResponseEntity.ok(mediumService.recuperarTodos().stream()
                .map(RecuperarMediumDTO::desdeModelo)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarMedium(@PathVariable Long id) {
        return ResponseEntity.ok(RecuperarMediumDTO.desdeModelo(mediumService.recuperar(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarMedium(@PathVariable Long id,
                                              @RequestBody ActualizarMediumDTO mediumDTO) {
        Medium medium = mediumService.recuperar(id);
        Medium actualizado = mediumDTO.aModelo(medium);
        mediumService.actualizar(actualizado);
        return ResponseEntity.ok(RecuperarMediumDTO.desdeModelo(actualizado));

    }

    @PatchMapping("/{mediumExorcistaId}/exorcizar/{mediumPoseidoId}")
    public ResponseEntity<?> exorcizar(@PathVariable Long mediumExorcistaId,
                                       @PathVariable Long mediumPoseidoId) {
        mediumService.exorcizar(mediumExorcistaId, mediumPoseidoId);
        return ResponseEntity.ok(RecuperarMediumDTO.desdeModelo(mediumService.recuperar(mediumExorcistaId)));
    }

    @PatchMapping("/descansar/{id}")
    public ResponseEntity<?> descansar(@PathVariable Long id) {
        mediumService.descansar(id);
        return ResponseEntity.ok(RecuperarMediumDTO.desdeModelo(mediumService.recuperar(id)));
    }
}