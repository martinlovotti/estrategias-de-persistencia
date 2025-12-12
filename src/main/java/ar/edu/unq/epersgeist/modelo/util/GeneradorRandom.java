package ar.edu.unq.epersgeist.modelo.util;

import java.util.Random;

public class GeneradorRandom implements GeneradorEntero {
    private final Random random = new Random();

    @Override
    public Integer getRandom(Integer limite) {
        return random.nextInt(limite) + 1;
    }
}


