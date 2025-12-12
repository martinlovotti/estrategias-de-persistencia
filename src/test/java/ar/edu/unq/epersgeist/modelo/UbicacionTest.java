package ar.edu.unq.epersgeist.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UbicacionTest {

    @Test
    void testUbicacionCamposNulos(){
        assertThrows(IllegalArgumentException.class, () ->
                new Ubicacion((String) null)
        );
        assertThrows(IllegalArgumentException.class, () ->
                new Ubicacion("")
        );
    }

    @Test
    void testConectar() {
        Ubicacion origen = new Ubicacion("quilmes", 50, tipoUbicacion.CEMENTERIO);
        Ubicacion destino = new Ubicacion("berazategui", 80, tipoUbicacion.SANTUARIO);

        origen.conectar(destino, 50L);

        assertEquals(1, origen.getConexiones().size());
        assertThrows(IllegalArgumentException.class, () -> origen.conectar(destino, 120L));
        assertThrows(IllegalArgumentException.class, () -> origen.conectar(destino, -10L));
    }
}
