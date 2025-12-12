package ar.edu.unq.epersgeist.modelo.excepciones;

public class ExorcistaConDistintaUbicacionException extends RuntimeException {
    public ExorcistaConDistintaUbicacionException() {
        super("Los mediums no se encuentran en la misma ubicación para poder exorcisar");
    }
}
