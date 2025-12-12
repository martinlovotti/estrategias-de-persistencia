package ar.edu.unq.epersgeist.modelo.excepciones;

public class ExpirituYaConectadoException extends RuntimeException {
    public ExpirituYaConectadoException() {
        super("Ya hay una conexion con este espiritu");
    }
}
