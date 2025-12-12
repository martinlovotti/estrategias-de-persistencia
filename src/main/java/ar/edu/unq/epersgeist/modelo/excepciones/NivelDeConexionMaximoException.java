package ar.edu.unq.epersgeist.modelo.excepciones;

public class NivelDeConexionMaximoException extends RuntimeException {
    public NivelDeConexionMaximoException() {
        super("El espiritu alcanzó el nivel maximo de conexion");
    }
}
