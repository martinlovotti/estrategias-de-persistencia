package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.NivelDeConexionMaximoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EspirituTest {

    private Espiritu espiritu;
    private Espiritu espirituMax;
    private Medium medium;

    @BeforeEach
    void setUp() {
        espiritu = new Espiritu("Fuego", 5, "Ignis");
        espirituMax = new Espiritu("Electrico", 100, "Electron");
        medium = new Medium ("pepita",  500, 400);
    }

    @Test
    void aumentarConexionTest() {
        espiritu.aumentarConexion(medium);
        assertEquals(espiritu.getNivelDeConexion(), 15);
    }
    @Test
    void alAumentarConexionDeUnEspirituConNivelMaximoNoAumentaElNivel() {
        assertThrows(NivelDeConexionMaximoException.class, () -> {
            espirituMax.aumentarConexion(medium);
        });
        assertEquals(espirituMax.getNivelDeConexion(), 100);
    }
}
