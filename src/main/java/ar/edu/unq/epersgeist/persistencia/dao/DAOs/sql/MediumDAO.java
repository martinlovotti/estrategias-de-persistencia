package ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql;

import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.entity.MediumSQL;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.MediumInexistenteEnBDException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediumDAO extends JpaRepository<MediumSQL, Long> {

    default MediumSQL crear(MediumSQL medium) {
        return save(medium);
    }

    default MediumSQL recuperar(Long mediumId) {
        return findById(mediumId)
                .orElseThrow(MediumInexistenteEnBDException::new);
    }

    default MediumSQL actualizar(MediumSQL medium) {
        if(!existsById(medium.getId())) {
            throw new MediumInexistenteEnBDException();
        }
        return save(medium);
    }

    default void eliminar(MediumSQL medium) {
        if (!existsById(medium.getId())) {
            throw new MediumInexistenteEnBDException();
        }
        delete(medium);
    }

    default List<MediumSQL> recuperarTodos() {
        return findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }
}

