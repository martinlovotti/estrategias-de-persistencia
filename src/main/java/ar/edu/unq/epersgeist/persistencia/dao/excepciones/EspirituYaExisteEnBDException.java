package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class EspirituYaExisteEnBDException extends RuntimeException{
    public EspirituYaExisteEnBDException() {
        super("El espíritu ya fue persistido y no puede volver a crearse");
    }
}
