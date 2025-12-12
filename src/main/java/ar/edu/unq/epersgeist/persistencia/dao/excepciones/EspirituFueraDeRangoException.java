package ar.edu.unq.epersgeist.persistencia.dao.excepciones;

public class EspirituFueraDeRangoException extends RuntimeException {

    public EspirituFueraDeRangoException() {
        super( "está fuera del rango permitido (2–5 km)");
    }
}

