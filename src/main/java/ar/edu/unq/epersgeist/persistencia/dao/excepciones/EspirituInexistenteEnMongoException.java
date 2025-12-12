package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class EspirituInexistenteEnMongoException extends RuntimeException {
    public EspirituInexistenteEnMongoException(long id) {
        super ("El espiritu con id " + id + "no se encuentra en MongoDB");
    }
}
