package ar.edu.unq.epersgeist.persistencia.dao.neo;

import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionYaExisteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.neo.entity.UbicacionNeo4J;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UbicacionNeo4JDAO extends Neo4jRepository<UbicacionNeo4J, Long> {

    default UbicacionNeo4J crear(UbicacionNeo4J u) {
        Optional<UbicacionNeo4J> buscada = findByNombre(u.getNombre());
        if (buscada.isPresent()) {
            throw new UbicacionYaExisteEnBDException();
        }
        return save(u);
    }

    Optional<UbicacionNeo4J> findByNombre(String nombre);

    default UbicacionNeo4J recuperar(Long id){
        return findById(id).
                orElseThrow(UbicacionInexistenteEnBDException::new);
    }

    default UbicacionNeo4J actualizar(UbicacionNeo4J ubi){
        if (!existsById(ubi.getId())){
            throw new UbicacionInexistenteEnBDException();
        }
        return save(ubi);
    }

    default void eliminar(Long id){
        if (!existsById(id)){
            throw new UbicacionInexistenteEnBDException();
        }
        deleteById(id);
    }

    @Query("""
        MATCH path = SHORTEST 1(a:Ubicacion {id: $idOrigen})-[:CONECTADA*]-(b:Ubicacion {id: $idDestino})
        RETURN nodes(path)
    """)
    List<UbicacionNeo4J> caminoMasCorto(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino);

    @Query("""
        MATCH path = (a:Ubicacion {id: $idOrigen})-[:CONECTADA*]-(b:Ubicacion {id: $idDestino})
        WITH path, reduce(total = 0, r IN relationships(path) | total + r.costoMana) AS costo
        RETURN nodes(path) ORDER BY costo ASC LIMIT 1
    """)
    List<UbicacionNeo4J> caminoMasRentable(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino);

    @Query("""
            MATCH (origen:Ubicacion {id: $idOrigen})-[:CONECTADA]->(destino:Ubicacion {id: $idDestino})
            RETURN COUNT(destino) > 0
            """)
    boolean estanConectadas(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino);

    @Query("MATCH (origen:Ubicacion {id: $idOrigen})-[c:CONECTADA]->(destino:Ubicacion {id: $idDestino}) " +
            "RETURN c.costoMana LIMIT 1")
    Integer obtenerCostoManaEntre(@Param("idOrigen") Long idOrigen, @Param("idDestino") Long idDestino);
}

