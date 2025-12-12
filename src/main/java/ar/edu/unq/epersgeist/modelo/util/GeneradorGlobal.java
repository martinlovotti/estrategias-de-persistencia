package ar.edu.unq.epersgeist.modelo.util;

import lombok.Setter;

public class GeneradorGlobal {
    @Setter
    private static GeneradorEntero estrategia = new GeneradorRandom();

    public static Integer getRandom(Integer limite) {
        return estrategia.getRandom(limite);
    }

    public static void reset() {
        estrategia = new GeneradorRandom();
    }
}

