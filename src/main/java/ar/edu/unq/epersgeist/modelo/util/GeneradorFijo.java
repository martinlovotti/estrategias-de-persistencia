package ar.edu.unq.epersgeist.modelo.util;

public class GeneradorFijo implements GeneradorEntero {
    private final int valor;

    public GeneradorFijo(int valor) {
        this.valor = valor;
    }

    @Override
    public Integer getRandom(Integer limite) {
        return valor;
    }

}

