package ar.edu.unq.epersgeist.modelo.excepciones;

public class ExorcistaSinAngelesException extends RuntimeException {
    public ExorcistaSinAngelesException() {
        super("El medium no tiene angeles conectados");
    }
}
