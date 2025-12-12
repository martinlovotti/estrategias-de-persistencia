package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituDominanteNoPuedeSerDominado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class EspirituTest {

    private Espiritu espiritu;
    private Espiritu angel;
    private Medium medium;
    private Ubicacion quilmes;
    private Ubicacion bernal;
  
  
    @BeforeEach
    void setUp() {
        quilmes = new Ubicacion("quilmes", 50,tipoUbicacion.CEMENTERIO);
        bernal = new Ubicacion("bernal", 75,tipoUbicacion.SANTUARIO);
      
        medium = new Medium ("pepita",1000,  500, quilmes);

        espiritu = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "Ignis");
        angel = new Espiritu(bernal, tipoEspiritu.ANGELICAL, 10, "Aqua");

        // Coordenadas simuladas para test (~4 km de distancia)
        espiritu.setCoordenada(new GeoJsonPoint(-58.270, -34.729)); // Lanús
        angel.setCoordenada(new GeoJsonPoint(-58.250, -34.705));    // Bernal

    }

    @Test
    void puedeDominarSiCumpleCondiciones() {
        espiritu.dominar(angel);
        assertTrue(angel.esDominado());
        assertEquals(espiritu, angel.getDominador());
    }

    @Test
    void DominarNoPuedeDominarASuDominante() {
        espiritu.setId(1L);
        angel.setId(2L);

        espiritu.dominar(angel);

        assertThrows(EspirituDominanteNoPuedeSerDominado.class, () -> angel.dominar(espiritu));
    }

    @Test
    void aumentarConexion(){
        espiritu.incrementarConexion(10);
        assertEquals(15, espiritu.getNivelDeConexion());
    }

    @Test
    void aumentarConexionAMasDe100(){
        espiritu.incrementarConexion(103);
        assertEquals(100, espiritu.getNivelDeConexion());
    }

    @Test
    void reducirConexionPorMasDe0(){
        espiritu.reducirConexion(103);
        assertEquals(0, espiritu.getNivelDeConexion());
    }


    @Test
    void fortalecerConexion(){
        espiritu.fortalecerConexion(20);
        assertEquals(9, espiritu.getNivelDeConexion());
    }

    @Test
    void crearConCamposNulos(){
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Espiritu(null, null, 4 ,null)
        );
    }

    @Test
    void alDescansarDemonioEnCementerioAumentaSuConexion() {
        espiritu.descansar();
        assertEquals(55,espiritu.getNivelDeConexion());
    }

    @Test
    void alDescansarAngelEnSantuarioAumentaSuConexion() {
        angel.descansar();
        assertEquals(85,angel.getNivelDeConexion());
    }

    @Test
    void alDescansarAngelEnCementerioNoAumentaConexion(){
        angel.setUbicacion(quilmes);
        angel.descansar();
        assertEquals(10,angel.getNivelDeConexion());
    }

    @Test
    void alDescansarDemonioEnSantuarioNoAumentaConexion(){
        espiritu.setUbicacion(bernal);
        espiritu.descansar();
        assertEquals(5,espiritu.getNivelDeConexion());
    }

    @Test
    void alDescansarNoSuperaElNivelMaximoDeConexion() {
        espiritu.setNivelDeConexion(98);
        espiritu.descansar();
        assertEquals(100,espiritu.getNivelDeConexion());
    }

    @Test
    void alLiberarseEsLibre() {
        espiritu.setMedium(medium);
        espiritu.liberarse();
        assertTrue(espiritu.esLibre());
    }

    @Test
    void moverEspirituConOtroMediumConectado() {
        GeoJsonPoint punto = new GeoJsonPoint(10,10);
        medium.setId(1L);
        espiritu.setMedium(medium);
        medium.setCoordenada(punto);
        espiritu.mover(bernal, punto,medium.getId());

        assertEquals(bernal, espiritu.getUbicacion());

    }

}
