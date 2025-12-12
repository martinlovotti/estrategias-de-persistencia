package ar.edu.unq.epersgeist.servicios;


import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;

import java.util.List;

public interface BusquedaService {
    void deleteAll();

    //SECCIÓN ESPÍRITUS
    EspirituES crear(EspirituES e);

    UbicacionES crearU(UbicacionES u);

    void eliminar(String id);

    EspirituES actualizar(EspirituES e);

    EspirituES recuperar(String id);

    List<EspirituES> recuperarTodos();

    //BÚSQUEDAS DE ESPÍRITUS
    //Busca espíritus cuyo nombre sea fonéticamente similar al del médium.
    List<EspirituES> buscarEspirituSimpatia(String nombreMedium);
    //Búsqueda difusa en descripciones tolerando errores tipográficos.
    List<EspirituES> buscarEspirituFuzzy(String texto);
    //Búsqueda exacta de términos (keywords/códigos).
    List<EspirituES> buscarEspirituExacto(String texto);
    //Busca una frase completa respetando el orden de las palabras.
    List<EspirituES> buscarEspirituFrase(String frase);
    //Busca documentos que contengan OBLIGATORIAMENTE ambos términos (AND).
    List<EspirituES> buscarEspirituEstricto(String termino1, String termino2);
    //Busca documentos que contengan AL MENOS UNO de los términos (OR).
    List<EspirituES> buscarEspirituFlexible(String termino1, String termino2);
    //Búsqueda Semántica Pura utilizando Inteligencia Artificial (ELSER).
    //Interpreta conceptos y significado, no palabras clave.
    List<EspirituES> buscarEspirituSemantico(String concepto);
    //Búsqueda Híbrida: Combina relevancia semántica (Vector) con coincidencia léxica (Texto).
    List<EspirituES> buscarEspirituHibrido(String busqueda);
    //Búsqueda Híbrida con Contexto: Filtra por TIPO y luego aplica búsqueda híbrida.
    List<EspirituES> buscarEspirituHibridoPorTipo(String tipo, String descripcion);
    //Rastreo de Resonancia: Encuentra espíritus similares a uno dado (More Like This).
    List<EspirituES> buscarEspiritusSimilares(String id);

    void eliminarU(String id);

    UbicacionES actualizarU(UbicacionES u);

    UbicacionES recuperarU(String id);

    List<UbicacionES> recuperarTodas();

    //BÚSQUEDAS DE UBICACIONES
    List<UbicacionES> buscarUbicacionFuzzy(String texto);
    List<UbicacionES> buscarUbicacionExacta(String texto);
    List<UbicacionES> buscarUbicacionFrase(String frase);
    List<UbicacionES> buscarUbicacionEstricta(String termino1, String termino2);
    List<UbicacionES> buscarUbicacionFlexible(String termino1, String termino2);
    List<UbicacionES> buscarUbicacionSemantico(String concepto);
    List<UbicacionES> buscarUbicacionHibrido(String busqueda);
    List<UbicacionES> buscarUbicacionHibridoPorTipo(String tipo, String descripcion);
    List<UbicacionES> buscarUbicacionesSimilares(String id);
}
