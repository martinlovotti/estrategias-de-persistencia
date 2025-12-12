package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.ExpirituYaConectadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MediumTest {

    private Espiritu espiritu;
    private Medium medium;

    @BeforeEach
    void setUp() {
        espiritu = new Espiritu("Fuego", 5, "Ignis");
        medium = new Medium ("pepita",  500, 400);
    }

    @Test
    void alConectarseAUnEspirituLoConoce() {
        medium.conectarseAEspiritu(espiritu);
        assertEquals(medium.getEspiritus().size(), 1);
    }

    @Test
    void alConectarseAUnEspirutuQueYaConoceNoLoAgrega() {
        medium.conectarseAEspiritu(espiritu);
        assertThrows(ExpirituYaConectadoException.class, () -> {
            medium.conectarseAEspiritu(espiritu);
        });
        assertEquals(medium.getEspiritus().size(), 1);
        assertTrue(medium.getEspiritus().contains(espiritu));
    }
}
