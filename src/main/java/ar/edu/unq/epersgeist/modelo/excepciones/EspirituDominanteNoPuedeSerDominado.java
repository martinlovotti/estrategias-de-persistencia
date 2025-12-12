package ar.edu.unq.epersgeist.modelo.excepciones;

public class EspirituDominanteNoPuedeSerDominado extends RuntimeException {
    public EspirituDominanteNoPuedeSerDominado() {
        super("El espiritu Dominante No puede dominar a su dominante");
    }
}
