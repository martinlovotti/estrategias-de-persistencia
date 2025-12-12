package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class MediumYaExisteEnBDException extends RuntimeException{
    public MediumYaExisteEnBDException() {
        super("Ya existe un medium con ese nombre o ID");
    }
}
