package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.dto.espiritu.*;
import ar.edu.unq.epersgeist.controller.dto.medium.RecuperarMediumDTO;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/espiritu")
public class EspirituController {
    private final EspirituService espirituService;
    private final UbicacionService ubicacionService;
    private final MediumService mediumService;
    public EspirituController (EspirituService e, UbicacionService u, MediumService m){this.espirituService = e; this.ubicacionService = u; this.mediumService = m;}

    @PostMapping
    public ResponseEntity<RecuperarEspirituDTO> crearEspiritu(@RequestBody CrearEspirituDTO espirituDTO) {
        Ubicacion ubicacion = ubicacionService.recuperar(espirituDTO.ubicacionId());
        Espiritu espiritu = espirituDTO.aModelo(ubicacion);
        espirituService.crear(espiritu);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(RecuperarEspirituDTO.desdeModelo(espiritu));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarEspiritu(@PathVariable("id") Long id) {
        Espiritu espiritu = espirituService.recuperar(id);
        return ResponseEntity.ok(RecuperarEspirituDTO.desdeModelo(espiritu));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEspiritu(@PathVariable("id") Long id, @RequestBody ActualizarEspirituDTO espirituDTO) {
        Espiritu e = espirituService.recuperar(id);
        e.setNombre(espirituDTO.nombre());
        espirituService.actualizar(e);
        return ResponseEntity.ok(RecuperarEspirituDTO.desdeModelo(e));

    }

    @GetMapping
    public ResponseEntity<List<RecuperarEspirituDTO>> recuperarTodosLosEspiritus() {
        List<Espiritu> espiritus = espirituService.recuperarTodos();

        List<RecuperarEspirituDTO> dtos = espiritus.stream()
                .map(RecuperarEspirituDTO::desdeModelo)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/demonios")
    public ResponseEntity<List<RecuperarEspirituDTO>> recuperarDemonios(@RequestParam Sort.Direction direccion,
                                                                        @RequestParam Integer pagina,
                                                                        @RequestParam Integer cantidadPorPagina) {

        List<Espiritu> demonios = espirituService.espiritusDemoniacos(direccion, pagina, cantidadPorPagina);

        List<RecuperarEspirituDTO> dtos = demonios.stream()
                .map(RecuperarEspirituDTO::desdeModelo)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @PatchMapping("/{id}/conectar/{mediumId}")
    public ResponseEntity<?> conectar(@PathVariable Long id,
                                      @PathVariable Long mediumId) {
        espirituService.conectar(id, mediumId);
        Espiritu e = espirituService.recuperar(id);
        return ResponseEntity.ok(RecuperarEspirituDTO.desdeModelo(e));
    }

    @GetMapping("/{mediumId}/espiritus")
    public ResponseEntity<List<RecuperarEspirituDTO>> espiritusConectadosA(@PathVariable Long mediumId) {

        List<Espiritu> espiritus = mediumService.espiritus(mediumId);

        List<RecuperarEspirituDTO> dtos = espiritus.stream()
                .map(RecuperarEspirituDTO::desdeModelo)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @PatchMapping("/{mediumId}/invocar/{espirituId}")
    public ResponseEntity<?> invocar(@PathVariable Long mediumId,
                                                        @PathVariable Long espirituId) {

        mediumService.invocar(mediumId, espirituId);
        Espiritu e = espirituService.recuperar(espirituId);
        return ResponseEntity.ok(RecuperarEspirituDTO.desdeModelo(e));
    }

    @PatchMapping("/{mediumId}/mover")
    public ResponseEntity<?> mover(@PathVariable Long mediumId,
                                   @RequestParam double lat,
                                   @RequestParam double lon) {

        mediumService.mover(mediumId,lat, lon);
        Medium m = mediumService.recuperar(mediumId);
        return ResponseEntity.ok(RecuperarMediumDTO.desdeModelo(m));
    }

    @PatchMapping("/{espirituDominanteId}/conectar/{espirituADominarId}")
    public ResponseEntity<?> dominar(@PathVariable Long espirituDominanteId,
                                      @PathVariable Long espirituADominarId) {
        espirituService.dominar(espirituDominanteId, espirituADominarId);
        Espiritu e = espirituService.recuperar(espirituDominanteId);
        return ResponseEntity.ok(RecuperarEspirituDTO.desdeModelo(e));
    }

}
