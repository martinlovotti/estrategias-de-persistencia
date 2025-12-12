package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.dto.espiritu.RecuperarEspirituDTO;
import ar.edu.unq.epersgeist.controller.dto.medium.RecuperarMediumDTO;
import ar.edu.unq.epersgeist.controller.dto.ubicacion.*;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/ubicacion")
public class UbicacionController {

    private final UbicacionService ubicacionService;

    public UbicacionController(UbicacionService u) {
        this.ubicacionService = u;
    }

    @PostMapping
    public ResponseEntity<?> crearUbicacion(@RequestBody CrearUbicacionDTO ubicacionDTO) {
            Ubicacion ubicacion = ubicacionDTO.aModelo();
            ubicacionService.crear(ubicacion);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(RecuperarUbicacionDTO.desdeModelo(ubicacion));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarUbicacion(@PathVariable ("id") Long id) {
        Ubicacion ubicacion = ubicacionService.recuperar(id);
        return ResponseEntity.ok(RecuperarUbicacionDTO.desdeModelo(ubicacion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUbicacion(@PathVariable("id") Long id, @RequestBody ActualizarUbicacionDTO ubicacionDTO) {
        Ubicacion u = ubicacionService.recuperar(id);
        u.setNombre(ubicacionDTO.nombre());
        ubicacionService.actualizar(u);
        return ResponseEntity.ok(RecuperarUbicacionDTO.desdeModelo(u));
    }

    @GetMapping
    public ResponseEntity<?> recuperarTodasLasUbicaciones() {
        List<Ubicacion> ubicaciones = ubicacionService.recuperarTodos();
        // Convertimos cada ubicacion
        List<RecuperarUbicacionDTO> dtos = ubicaciones.stream()
                .map(RecuperarUbicacionDTO::desdeModelo)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/espiritus")
    public ResponseEntity<?> espiritusEnUbicacion(@PathVariable Long id) {
        List<Espiritu> espiritus = ubicacionService.espiritusEn(id);
        List<RecuperarEspirituDTO> dtos = espiritus.stream()
                .map(RecuperarEspirituDTO::desdeModelo)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/mediumsSinEspiritus")
    public ResponseEntity<?> mediumsSinEspiritusEnUbicacion(@PathVariable Long id) {
        List<Medium> mediums = ubicacionService.mediumsSinEspiritusEn(id);
        List<RecuperarMediumDTO> dtos = mediums.stream()
                .map(RecuperarMediumDTO::desdeModelo)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/{idOrigen}/conectar/{idDestino}")
    public ResponseEntity<?> conectarUbicaciones(
            @PathVariable Long idOrigen,
            @PathVariable Long idDestino,
            @RequestBody Map<String, Long> body) {

        Long costo = body.get("costo");
        if (costo == null) {
            throw new IllegalArgumentException("Debe indicar el costo de la conexión");
        }

        ubicacionService.conectar(idOrigen, idDestino, costo);
        return ResponseEntity.ok(Map.of("mensaje", "Ubicaciones conectadas correctamente"));
    }

    @GetMapping("/estanConectadas/{idOrigen}/{idDestino}")
    public ResponseEntity<Map<String, Object>> estanConectadas(
            @PathVariable Long idOrigen,
            @PathVariable Long idDestino) {
        boolean conectadas = ubicacionService.estanConectadas(idOrigen, idDestino);

        String mensaje = conectadas
                ? String.format("Las ubicaciones %d y %d están conectadas.", idOrigen, idDestino)
                : String.format("Las ubicaciones %d y %d NO están conectadas.", idOrigen, idDestino);

        return ResponseEntity.ok(Map.of(
                "response_code", 200,
                "description", mensaje,
                "conectadas", conectadas
        ));
    }

    @GetMapping("/sobrecargadas")
    public ResponseEntity<List<RecuperarUbicacionDTO>> ubicacionesSobrecargadas(
            @RequestParam("umbral") Integer umbralDeEnergia) {

        List<Ubicacion> ubicaciones = ubicacionService.ubicacionesSobrecargadas(umbralDeEnergia);

        List<RecuperarUbicacionDTO> dtos = ubicaciones.stream()
                .map(RecuperarUbicacionDTO::desdeModelo)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/caminoCorto/{idOrigen}/{idDestino}")
    public ResponseEntity<List<RecuperarUbicacionDTO>> caminoMasCorto(
            @PathVariable Long idOrigen,
            @PathVariable Long idDestino) {

        List<Ubicacion> camino = ubicacionService.caminoMasCorto(idOrigen, idDestino);

        List<RecuperarUbicacionDTO> dto = camino.stream()
                .map(RecuperarUbicacionDTO::desdeModelo)
                .toList();

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/caminoRentable/{idOrigen}/{idDestino}")
    public ResponseEntity<List<RecuperarUbicacionDTO>> caminoMasRentable(
            @PathVariable Long idOrigen,
            @PathVariable Long idDestino) {

        List<Ubicacion> camino = ubicacionService.caminoMasRentable(idOrigen, idDestino);
        List<RecuperarUbicacionDTO> dtos = camino.stream()
                .map(RecuperarUbicacionDTO::desdeModelo)
                .toList();
        return ResponseEntity.ok(dtos);
    }

}
