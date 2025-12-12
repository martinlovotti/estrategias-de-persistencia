package ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoEncontradoException;
import ar.edu.unq.epersgeist.modelo.tipoEspiritu;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.EspirituSQL;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.MediumSQL;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnBDException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EspirituDAO extends JpaRepository<EspirituSQL, Long> {

    @Query("FROM Espiritu e WHERE e.tipo = :tipo")
    List<EspirituSQL> findByTipo(@Param("tipo") tipoEspiritu tipo, Pageable pageable);

    default List<EspirituSQL> espiritusDemoniacos(Sort.Direction direccion, Integer pagina, Integer cantidadPorPagina) {
        Sort sort = Sort.by(direccion, "nivelDeConexion");
        Pageable pageable = PageRequest.of(pagina - 1, cantidadPorPagina, sort);

        return findByTipo(tipoEspiritu.DEMONIACO, pageable);
    }

    @Query("FROM Espiritu e WHERE e.medium = :medium "
            + "AND (:tipo IS NULL OR e.tipo = :tipo)")
    List<EspirituSQL> recuperarTodosDelMedium(@Param("medium") MediumSQL medium,
                                       @Param("tipo") tipoEspiritu tipo);


    default EspirituSQL recuperar(Long id) {
        return findById(id)
                .orElseThrow(EspirituInexistenteEnBDException::new);
    }

    default void eliminar(Long id) {
        if (!existsById(id)) {
            throw new EspirituNoEncontradoException();
        }
        deleteById(id);
    }

    default EspirituSQL crear(EspirituSQL espiritu) {
        return save(espiritu);
    }

    default EspirituSQL actualizar(EspirituSQL espiritu) {
        if (!existsById(espiritu.getId())) {
            throw new EspirituNoEncontradoException();
        }
        return save(espiritu);
    }

    default List<EspirituSQL> recuperarTodos() {
        return findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }
}