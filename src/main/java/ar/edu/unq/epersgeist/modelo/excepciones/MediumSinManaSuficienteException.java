package ar.edu.unq.epersgeist.modelo.excepciones;

public class MediumSinManaSuficienteException extends RuntimeException {
    public MediumSinManaSuficienteException() {
        super("El medium no tiene mana suficiente");
    }
}
