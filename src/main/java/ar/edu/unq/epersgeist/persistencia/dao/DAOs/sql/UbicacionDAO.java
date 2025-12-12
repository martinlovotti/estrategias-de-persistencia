package ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql;

import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.EspirituSQL;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.MediumSQL;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.UbicacionSQL;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionYaExisteEnBDException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UbicacionDAO extends  JpaRepository<UbicacionSQL, Long>{

    default UbicacionSQL crear(UbicacionSQL u) {
        Optional<UbicacionSQL> buscada = findByNombre(u.getNombre());
        if (buscada.isPresent()) {
            throw new UbicacionYaExisteEnBDException();
        }
        return save(u);
    }

    Optional<UbicacionSQL> findByNombre(String nombre);

    default UbicacionSQL recuperar(Long id){
        return findById(id).
                orElseThrow(UbicacionInexistenteEnBDException::new);
    }

    default List<UbicacionSQL> recuperarTodos(){
        return findAllByOrderByNombreAsc();
    }

    List<UbicacionSQL> findAllByOrderByNombreAsc();

    default void eliminar(Long id){
        if (!existsById(id)){
            throw new UbicacionInexistenteEnBDException();
        }
        deleteById(id);
    }

    default UbicacionSQL actualizar(UbicacionSQL ubi){
        if (!existsById(ubi.getId())){
            throw new UbicacionInexistenteEnBDException();
        }
        return save(ubi);
    }

    @Query("""
       FROM Medium m
       WHERE m.ubicacion.id = :ubicacionId
       AND NOT EXISTS (SELECT 1 FROM Espiritu e WHERE e.medium = m)
       """)
    List<MediumSQL> mediumsSinEspiritusEn(Long ubicacionId);


    @Query("""
            FROM Espiritu e 
            WHERE e.ubicacion.id = :ubicacionId
            ORDER BY e.nombre ASC
            """)
    List<EspirituSQL> espiritusEn(Long ubicacionId);


    @Query("""
        SELECT e.ubicacion
        FROM Espiritu e
        WHERE e.ubicacion.tipo = tipoUbicacion.SANTUARIO
        GROUP BY e.ubicacion
        ORDER BY SUM(CASE WHEN e.tipo = tipoEspiritu.DEMONIACO THEN 1 ELSE 0 END) -
                 SUM(CASE WHEN e.tipo = tipoEspiritu.ANGELICAL THEN 1 ELSE 0 END) DESC
        LIMIT 1
    """)
    UbicacionSQL santuarioMasCorrupto();

    @Query("""
        SELECT e.medium
        FROM Espiritu e
        WHERE e.tipo = tipoEspiritu.DEMONIACO 
            AND e.ubicacion.id = :ubicacionId AND e.medium IS NOT NULL
        GROUP BY e.medium
        ORDER BY COUNT(e) DESC
        LIMIT 1
    """)
    MediumSQL mediumConMasDemoniosEn(@Param("ubicacionId") Long ubicacionId);

    @Query("""
        SELECT COUNT(e)
        FROM Espiritu e
        WHERE e.tipo = tipoEspiritu.DEMONIACO
            AND e.ubicacion.id = :ubicacionId
    """)
    int cantDemoniosEn(@Param("ubicacionId") Long ubicacionId);

    @Query("""
        SELECT COUNT(e) 
        FROM Espiritu e 
        WHERE e.tipo = tipoEspiritu.DEMONIACO 
            AND e.ubicacion.id = :ubicacionId 
            AND e.medium IS NULL
        """)
    int cantDemoniosLibresEn(@Param("ubicacionId") Long ubicacionId);

    @Query("SELECT u FROM UbicacionSQL u WHERE u.energia > :umbral")
    List<UbicacionSQL> ubicacionesSobrecargadas(@Param("umbral") int umbralDeEnergia);

}
