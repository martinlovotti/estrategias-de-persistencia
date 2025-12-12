package ar.edu.unq.epersgeist.persistencia.dao.elastic;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoEncontradoException;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnBDException;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public interface EspirituESDAO extends ElasticsearchRepository<EspirituES, String> {

    // --- MÉTODOS DEFAULT PARA CRUD MANUAL ---
    default EspirituES crear(EspirituES espiritu) {
        return save(espiritu);
    }

    default EspirituES recuperar(String id) {
        return findById(id).orElseThrow(EspirituInexistenteEnBDException::new);
    }

    default void eliminar(String id) {
        EspirituES existente = findById(id).orElseThrow(EspirituNoEncontradoException::new);
        delete(existente);
    }

    default EspirituES actualizar(EspirituES espiritu) {
        if (!existsById(espiritu.getId())) throw new EspirituNoEncontradoException();
        return save(espiritu);
    }

    default List<EspirituES> recuperarTodos() {
        List<EspirituES> resultado = new ArrayList<>();
        findAll().forEach(resultado::add);
        return resultado;
    }


    default void eliminarTodos() {
        deleteAll();
    }

    /**
     * Fuzzy / Exacta / Estricta / Flexible / Frase → búsquedas léxicas con distintos niveles de tolerancia.
     * Simpatía onomástica → fuzzy sobre nombre + filtro por tipo.
     * Semántica / Híbrida / Híbrida por tipo → usan el modelo ELSER para significado.
     * Similares → more_like_this para encontrar documentos parecidos.
     */


    //INVESTIGACIÓN LÉXICA
    // Busca espíritus cuya descripción contenga términos similares al texto dado,
    // permitiendo variaciones gracias al fuzziness (AUTO → tolera errores ortográficos).
    @Query("""
    {
      "match": {
        "descripcion": { "query": "?0", "fuzziness": "AUTO" }
      }
    }
    """)
    SearchHits<EspirituES> buscarDescripcionFuzzy(String s);

    // Busca espíritus cuya descripción contenga exactamente el término indicado,
    // sin tolerancia a errores ni variaciones (match directo).
    @Query("""
    {
      "match": { "descripcion": "?0" }
    }
    """)
    SearchHits<EspirituES> buscarDescripcionExacta(String texto);

    // Busca espíritus cuya descripción cumpla con **ambos** términos (AND lógico).
    // Solo devuelve resultados que contengan los dos valores buscados.
    @Query("""
    {
      "bool": {
        "must": [
          { "match": { "descripcion": "?0" } },
          { "match": { "descripcion": "?1" } }
        ]
      }
    }
    """)
    SearchHits<EspirituES> buscarDescripcionEstricta(String t1, String t2);

    // Busca espíritus cuya descripción cumpla con **al menos uno** de los términos (OR lógico).
    // Con minimum_should_match=1 basta que aparezca uno de los dos.
    @Query("""
    {
      "bool": {
        "should": [
          { "match": { "descripcion": "?0" } },
          { "match": { "descripcion": "?1" } }
        ],
        "minimum_should_match": 1
      }
    }
    """)
    SearchHits<EspirituES> buscarDescripcionFlexible(String t1, String t2);

    // Busca espíritus cuya descripción contenga la frase exacta indicada,
    // respetando el orden y proximidad de las palabras.
    @Query("""
    {
      "match_phrase": { "descripcion": "?0" }
    }
    """)
    SearchHits<EspirituES> buscarFraseExacta(String frase);

    // Busca espíritus de tipo DEMONIACO cuyo nombre sea fonéticamente similar al del médium.
    // Usa fuzziness=2 para tolerar diferencias de hasta dos caracteres.
    @Query("""
    {
      "bool": {
        "filter": [ { "match": { "tipo": "DEMONIACO" } } ],
        "must": [
          { "match": { "nombre": { "query": "?0", "fuzziness": "2" } } }
        ]
      }
    }
    """)
    SearchHits<EspirituES> buscarSimpatiaOnomastica(String nombreMedium);

    //INVESTIGACIÓN SEMÁNTICA (IA)
    // Busca espíritus usando un modelo semántico (ELSER v2) que interpreta el significado
    //Mejora la relevancia: permite encontrar documentos que hablan de lo mismo aunque usen vocabulario distinto.
    // de la descripción, no solo coincidencia literal de palabras.
    @Query("""
    {
      "sparse_vector": {
        "field": "descripcion_vector.tokens",
        "inference_id": ".elser_model_2",
        "query": "?0"
      }
    }
    """)
    SearchHits<EspirituES> busquedaSemantica(String concepto);

    // Combina búsqueda léxica (match tradicional) con búsqueda semántica (ELSER).
    // Aplica mayor peso (boost) a la parte semántica.
    @Query("""
    {
      "bool": {
        "should": [
          { "match": { "descripcion": { "query": "?0", "boost": 1.0 } } },
          { "sparse_vector": { "field": "descripcion_vector.tokens", "inference_id": ".elser_model_2", "query": "?0", "boost": 2.0 } }
        ]
      }
    }
    """)
    SearchHits<EspirituES> busquedaHibrida(String texto);

    // Igual que la híbrida, pero además filtra por tipo de espíritu.
    // Requiere que el tipo coincida y luego aplica búsqueda híbrida en la descripción.
    @Query("""
    {
      "bool": {
        "filter": [ { "match": { "tipo": "?0" } } ],
        "should": [
          { "match": { "descripcion": { "query": "?1", "boost": 1.0 } } },
          { "sparse_vector": { "field": "descripcion_vector.tokens", "inference_id": ".elser_model_2", "query": "?1", "boost": 2.0 } }
        ],
        "minimum_should_match": 1
      }
    }
    """)
    SearchHits<EspirituES> busquedaHibridaPorTipo(String tipo, String descripcion);


    // Busca espíritus similares a otro documento dado por su ID,
    // comparando campos "descripcion" y "nombre". Usa more_like_this para encontrar
    // coincidencias en vocabulario y estilo.
    @Query("""
    {
      "more_like_this": {
        "fields": ["descripcion", "nombre"],
        "like": [ { "_id": "?0" } ],
        "min_term_freq": 1,
        "min_doc_freq": 1,
        "max_query_terms": 12
      }
    }
    """)
    SearchHits<EspirituES> buscarSimilares(String id);
}