package ar.edu.unq.epersgeist.modelo.excepciones;

public class EspirituNoEncontradoException extends RuntimeException {
    public EspirituNoEncontradoException() {
        super("El Espiritu ya pertenece a un Medium o Están en distintas ubicaciones");
    }
}
