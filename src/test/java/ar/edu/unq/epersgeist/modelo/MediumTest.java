package ar.edu.unq.epersgeist.modelo;

import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoEstaLibreException;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoPuedeSerInvocadoException;
import ar.edu.unq.epersgeist.modelo.excepciones.ExorcistaConDistintaUbicacionException;
import ar.edu.unq.epersgeist.modelo.excepciones.ExorcistaSinAngelesException;
import ar.edu.unq.epersgeist.modelo.util.GeneradorFijo;
import ar.edu.unq.epersgeist.modelo.util.GeneradorGlobal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MediumTest {

    private Espiritu demonio;
    private Espiritu angel;
    private Espiritu angelito;
    private Medium mediumAngus;
    private Medium mediumMalcolm;
    private Medium mediumPedro;
    private Ubicacion bera;
    private Ubicacion quilmes;

    @BeforeEach
    void setUp() {
        bera = new Ubicacion("Berazategui", 100, tipoUbicacion.SANTUARIO);
        quilmes = new Ubicacion("Quilmes", 200, tipoUbicacion.CEMENTERIO);
        mediumAngus = new Medium ("Angus", 1000,  500, bera);
        mediumMalcolm = new Medium ("Malcolm", 500, 5, bera);
        mediumPedro = new Medium ("Pedro", 700,  500, quilmes);
        demonio = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 10, "demon");
        angelito = new Espiritu(bera, tipoEspiritu.ANGELICAL, 5, "angel");
        angel = new Espiritu(bera, tipoEspiritu.ANGELICAL, 20, "angel");

    }

    @Test
    void testRecuperarMana() {
        mediumAngus.recuperarMana(50);
        assertEquals(550, mediumAngus.getMana());
    }

    @Test
    void testDecrementarMana() {
        mediumAngus.decrementarMana(50);
        assertEquals(450, mediumAngus.getMana());
    }

    @Test
    void alDescansarIncrementaElManaYElAngelAumentaConexionPeroElDemonioNo() {
        List<Espiritu> espiritus = new ArrayList<>();
        demonio.setUbicacion(bera);
        demonio.conectarConMedium(mediumAngus);
        espiritus.add(demonio);
        espiritus.add(angel);
        mediumAngus.descansar(espiritus);
        assertEquals(650, mediumAngus.getMana());
        assertEquals(100,angel.getNivelDeConexion());
        assertEquals(10,demonio.getNivelDeConexion());
    }

    @Test
    void exorcizarExitosoLiberaAlDemonioDelMediumAExorcizar() {
        Espiritu angel = new Espiritu(bera,tipoEspiritu.ANGELICAL, 20, "Angelito");
        Espiritu demonio2 = new Espiritu(bera,tipoEspiritu.DEMONIACO, 10, "Demonio2");
        angel.setMedium(mediumAngus);
        demonio2.setMedium(mediumMalcolm);

        GeneradorGlobal.setEstrategia(new GeneradorFijo(10));

        mediumAngus.exorcizar(new ArrayList<>(List.of(angel)),new ArrayList<>(List.of(demonio2)));
        assertNull(demonio2.getMedium());
        assertNotNull(angel.getMedium());

        GeneradorGlobal.reset();
    }

    @Test
    void exorcizarFallidoLiberaAlAngelDelMediumExorcista() {
        Espiritu angel = new Espiritu(bera,tipoEspiritu.ANGELICAL, 0, "Angelito");
        Espiritu demonio2 = new Espiritu(bera,tipoEspiritu.DEMONIACO, 10, "Demonio2");
        angel.setMedium(mediumAngus);
        demonio2.setMedium(mediumMalcolm);

        GeneradorGlobal.setEstrategia(new GeneradorFijo(10));

        mediumAngus.exorcizar(new ArrayList<>(List.of(angel)),new ArrayList<>(List.of(demonio2)));
        assertNull(angel.getMedium());
        assertNotNull(demonio2.getMedium());

        GeneradorGlobal.reset();
    }

    @Test
    void alInvocarElManaDelMediumDisminuyeEn10Puntos() {
        mediumAngus.invocar(angel);
        assertEquals(490, mediumAngus.getMana());
    }

    @Test
    void alInvocarElEspirituEstaEnLaMismaUbicacionQueElMedium() {
        mediumAngus.invocar(angel);
        assertEquals(mediumAngus.getUbicacion(), angel.getUbicacion());
    }

    //-------------- Casos desfavorables

    @Test
    void instanciarMediumConCamposNulos(){
        assertThrows(IllegalArgumentException.class, () ->
                new Medium(null, 500, 100,null)
        );
    }

    @Test
    void alDecrementarManaNoQuedaPorDebajoDeCero() {
        mediumAngus.decrementarMana(550);
        assertEquals(0, mediumAngus.getMana());
    }

    @Test
    void exorcizarSinAngelesLanzaExorcistaSinAngelesException() {
        assertThrows(ExorcistaSinAngelesException.class, () -> {
            mediumAngus.exorcizar(new ArrayList<>(List.of()), new ArrayList<>(List.of()));
        });
    }

    @Test
    void alInvocarUnEspirituConectadoLanzaEspirituNoEstaLibreException() {
        demonio.setMedium(mediumMalcolm);
        assertThrows(EspirituNoEstaLibreException.class, () -> {
            mediumAngus.invocar(demonio);
        });
    }

    @Test
    void alInvocarUnEspirituSinManaSuficienteNoDisminuye() {
        mediumMalcolm.invocar(angel);

        assertEquals(5, mediumMalcolm.getMana());
    }

    @Test
    void alInvocarDemonioEnSantuariaLanzaException(){
        assertThrows(EspirituNoPuedeSerInvocadoException.class, () ->{
            mediumMalcolm.invocar(demonio);
        });


    }

    @Test
    void exorcizarConDistintasUbicacionesLanzaExcpecion() {
        assertThrows(ExorcistaConDistintaUbicacionException.class, () ->{
            Espiritu angel = new Espiritu(quilmes,tipoEspiritu.ANGELICAL, 0, "Angelito");
            Espiritu demonio2 = new Espiritu(bera,tipoEspiritu.DEMONIACO, 10, "Demonio2");
            angel.setMedium(mediumPedro);
            demonio2.setMedium(mediumMalcolm);

            GeneradorGlobal.setEstrategia(new GeneradorFijo(10));

            mediumPedro.exorcizar(new ArrayList<>(List.of(angel)),new ArrayList<>(List.of(demonio2)));
            assertNull(angel.getMedium());
            assertNotNull(demonio2.getMedium());

            GeneradorGlobal.reset();
        });
    }

    @Test
    void alInvocarQuedanEnMismaCoordenadaYUbicacion(){
        GeoJsonPoint puntoAngel = new GeoJsonPoint(10.00,10.00);
        GeoJsonPoint puntoMedium = new GeoJsonPoint(10.02,10.02);
        mediumMalcolm.recuperarMana(10);
        mediumMalcolm.setCoordenada(puntoMedium);
        angel.setCoordenada(puntoAngel);

        angel.setUbicacion(quilmes);

        assertNotEquals(mediumMalcolm.getCoordenada(),angel.getCoordenada());
        assertNotEquals(mediumMalcolm.getUbicacion(),angel.getUbicacion());
        mediumMalcolm.invocar(angel);

        assertEquals(angel.getCoordenada(),mediumMalcolm.getCoordenada());
        assertEquals(angel.getUbicacion(),mediumMalcolm.getUbicacion());
    }

    @Test
    void moverCambiaDeCoordenadaYUbicacion(){
        mediumMalcolm.setId(1L);
        List<Espiritu> espiritus = new ArrayList<>();
        espiritus.add(demonio);
        demonio.conectarConMedium(mediumMalcolm);

        GeoJsonPoint puntoInicial = new GeoJsonPoint(10.00,10.00);
        GeoJsonPoint puntoFinal = new GeoJsonPoint(10.02,10.02);
        mediumMalcolm.setCoordenada(puntoInicial);

        assertEquals(mediumMalcolm.getCoordenada(),puntoInicial);

        mediumMalcolm.mover(quilmes,puntoFinal,espiritus);

        assertEquals(mediumMalcolm.getCoordenada(),puntoFinal);
    }

}
