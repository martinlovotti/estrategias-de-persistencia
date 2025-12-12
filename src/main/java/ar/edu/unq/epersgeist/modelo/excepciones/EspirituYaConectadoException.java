package ar.edu.unq.epersgeist.modelo.excepciones;

public class EspirituYaConectadoException extends RuntimeException {
    public EspirituYaConectadoException() {
        super("Ya hay una conexion con este espiritu");
    }
}
