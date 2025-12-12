package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.dto.busqueda.ResultadoBusquedaDTO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;
import ar.edu.unq.epersgeist.servicios.BusquedaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/busqueda")
@RequiredArgsConstructor
public class BusquedaController {

    private final BusquedaService busquedaService;

    //ENDPOINTS DE ESPÍRITUS
    @GetMapping("/espiritus/simpatia/{mediumName}")
    public List<ResultadoBusquedaDTO> simpatia(@PathVariable String mediumName) {
        return toDTOEspiritus(busquedaService.buscarEspirituSimpatia(mediumName));
    }

    @GetMapping("/espiritus/fuzzy")
    public List<ResultadoBusquedaDTO> fuzzyEspiritu(@RequestParam String q) {
        return toDTOEspiritus(busquedaService.buscarEspirituFuzzy(q));
    }

    @GetMapping("/espiritus/exacta")
    public List<ResultadoBusquedaDTO> exactoEspiritu(@RequestParam String q) {
        return toDTOEspiritus(busquedaService.buscarEspirituExacto(q));
    }

    @GetMapping("/espiritus/frase")
    public List<ResultadoBusquedaDTO> fraseEspiritu(@RequestParam String q) {
        return toDTOEspiritus(busquedaService.buscarEspirituFrase(q));
    }

    @GetMapping("/espiritus/estricta")
    public List<ResultadoBusquedaDTO> estrictaEspiritu(@RequestParam String t1, @RequestParam String t2) {
        return toDTOEspiritus(busquedaService.buscarEspirituEstricto(t1, t2));
    }

    @GetMapping("/espiritus/flexible")
    public List<ResultadoBusquedaDTO> flexibleEspiritu(@RequestParam String t1, @RequestParam String t2) {
        return toDTOEspiritus(busquedaService.buscarEspirituFlexible(t1, t2));
    }

    @GetMapping("/espiritus/semantica")
    public List<ResultadoBusquedaDTO> semanticoEspiritu(@RequestParam String q) {
        return toDTOEspiritus(busquedaService.buscarEspirituSemantico(q));
    }

    @GetMapping("/espiritus/hibrida")
    public List<ResultadoBusquedaDTO> hibridoEspiritu(@RequestParam String q) {
        return toDTOEspiritus(busquedaService.buscarEspirituHibrido(q));
    }

    @GetMapping("/espiritus/hibrida/tipo")
    public List<ResultadoBusquedaDTO> hibridoTipoEspiritu(@RequestParam String tipo, @RequestParam String q) {
        return toDTOEspiritus(busquedaService.buscarEspirituHibridoPorTipo(tipo, q));
    }

    @GetMapping("/espiritus/similares/{id}")
    public List<ResultadoBusquedaDTO> similaresEspiritu(@PathVariable String id) {
        return toDTOEspiritus(busquedaService.buscarEspiritusSimilares(id));
    }

    //ENDPOINTS DE UBICACIONES
    @GetMapping("/ubicaciones/fuzzy")
    public List<ResultadoBusquedaDTO> fuzzyUbicacion(@RequestParam String q) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionFuzzy(q));
    }

    @GetMapping("/ubicaciones/exacta")
    public List<ResultadoBusquedaDTO> exactaUbicacion(@RequestParam String q) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionExacta(q));
    }

    @GetMapping("/ubicaciones/frase")
    public List<ResultadoBusquedaDTO> fraseUbicacion(@RequestParam String q) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionFrase(q));
    }

    @GetMapping("/ubicaciones/estricta")
    public List<ResultadoBusquedaDTO> estrictaUbicacion(@RequestParam String t1, @RequestParam String t2) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionEstricta(t1, t2));
    }

    @GetMapping("/ubicaciones/flexible")
    public List<ResultadoBusquedaDTO> flexibleUbicacion(@RequestParam String t1, @RequestParam String t2) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionFlexible(t1, t2));
    }

    @GetMapping("/ubicaciones/semantica")
    public List<ResultadoBusquedaDTO> semanticoUbicacion(@RequestParam String q) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionSemantico(q));
    }

    @GetMapping("/ubicaciones/hibrida")
    public List<ResultadoBusquedaDTO> hibridoUbicacion(@RequestParam String q) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionHibrido(q));
    }

    @GetMapping("/ubicaciones/hibrida/tipo")
    public List<ResultadoBusquedaDTO> hibridoTipoUbicacion(@RequestParam String tipo, @RequestParam String q) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionHibridoPorTipo(tipo, q));
    }

    @GetMapping("/ubicaciones/similares/{id}")
    public List<ResultadoBusquedaDTO> similaresUbicacion(@PathVariable String id) {
        return toDTOUbicaciones(busquedaService.buscarUbicacionesSimilares(id));
    }

    // MAPPERS A DTO
    private List<ResultadoBusquedaDTO> toDTOEspiritus(List<EspirituES> lista) {
        return lista.stream()
                .map(ResultadoBusquedaDTO::desdeEspiritu)
                .collect(Collectors.toList());
    }

    private List<ResultadoBusquedaDTO> toDTOUbicaciones(List<UbicacionES> lista) {
        return lista.stream()
                .map(ResultadoBusquedaDTO::desdeUbicacion)
                .collect(Collectors.toList());
    }
}