package ar.edu.unq.epersgeist.modelo.excepciones;

public class EspirituNoEstaLibreException extends RuntimeException {
    public EspirituNoEstaLibreException() {
        super("El Espiritu ya pertenece a un Medium");
    }
}
