package ar.edu.unq.epersgeist.persistencia.dao.elastic;

import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionInexistenteEnBDException;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Repository
public interface UbicacionESDAO extends ElasticsearchRepository<UbicacionES, String> {

    //MÉTODOS DEFAULT PARA CRUD MANUAL
    default UbicacionES crear(UbicacionES u) {
        return save(u);
    }

    default UbicacionES recuperar(String id) {
        return findById(id).orElseThrow(UbicacionInexistenteEnBDException::new);
    }

    default void eliminar(String id) {
        UbicacionES existente = findById(id).orElseThrow(UbicacionInexistenteEnBDException::new);
        delete(existente);
    }

    default UbicacionES actualizar(UbicacionES ubicacion) {
        if (!existsById(ubicacion.getId())) throw new UbicacionInexistenteEnBDException();
        return save(ubicacion);
    }

    default void eliminarTodos() { deleteAll(); }

    //INVESTIGACIÓN LÉXICA
    @Query("""
    {
      "match": {
        "descripcion": { "query": "?0", "fuzziness": "AUTO" }
      }
    }
    """)
    SearchHits<UbicacionES> buscarDescripcionFuzzy(String texto);

    @Query("""
    {
      "match": { "descripcion": "?0" }
    }
    """)
    SearchHits<UbicacionES> buscarDescripcionExacta(String palabra);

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
    SearchHits<UbicacionES> buscarDescripcionEstricta(String t1, String t2);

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
    SearchHits<UbicacionES> buscarDescripcionFlexible(String t1, String t2);

    @Query("""
    {
      "match_phrase": { "descripcion": "?0" }
    }
    """)
    SearchHits<UbicacionES> buscarFraseExacta(String frase);

    //INVESTIGACIÓN SEMÁNTICA (IA)
    @Query("""
    {
      "sparse_vector": {
        "field": "descripcion_vector.tokens",
        "inference_id": ".elser_model_2",
        "query": "?0"
      }
    }
    """)
    SearchHits<UbicacionES> busquedaSemantica(String concepto);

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
    SearchHits<UbicacionES> busquedaHibrida(String texto);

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
    SearchHits<UbicacionES> busquedaHibridaPorTipo(String tipo, String descripcion);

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
    SearchHits<UbicacionES> buscarSimilares(String id);

    // Helper de Spring Data para filtrar sin query manual (usado en el Service)
    SearchHits<UbicacionES> findByTipo(String tipo);

    default List<UbicacionES> recuperarTodos() {
        List<UbicacionES> resultado = new ArrayList<>();
        findAll().forEach(resultado::add);
        return resultado;
    }

}