package ar.edu.unq.epersgeist.servicios.runner;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.*;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.*;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.modelo.util.GeneradorFijo;
import ar.edu.unq.epersgeist.modelo.util.GeneradorGlobal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class MediumServiceImplTest {
    @Autowired
    private MediumService mService;
    @Autowired
    private EspirituService eService;
    @Autowired
    private UbicacionService uService;
    @Autowired
    private TestService tService;
    private Medium mediumEnBera;
    private Medium mediumEnBD;
    private Medium mediumEnQuilmes;
    private Espiritu espirituConMediumEnBD;
    private Espiritu espirituLibre;
    private Espiritu espirituEnQuilmes;
    private Ubicacion bera;
    private Ubicacion quilmes;

    private Espiritu demonio;
    private Espiritu angel;
    private Espiritu angelito;
    private Medium mediumAngus;
    private Medium mediumMalcolm;

    private GeoJsonPoint quilmesPoint;
    private GeoJsonPoint beraPoint;

    private GeoJsonPoint q1;
    private GeoJsonPoint q2;
    private GeoJsonPoint q3;
    private GeoJsonPoint q4;
    private GeoJsonPolygon areaQuilmes;
    private GeoJsonPoint b1;
    private GeoJsonPoint b2;
    private GeoJsonPoint b3;
    private GeoJsonPoint b4;
    private GeoJsonPolygon areaBerazategui;
    private GeoJsonPoint puntoSeguro;

    @BeforeEach
    void prepare() {
        GeoJsonPoint q1 = new GeoJsonPoint(-58.27, -34.71);
        GeoJsonPoint q2 = new GeoJsonPoint(-58.24, -34.71);
        GeoJsonPoint q3 = new GeoJsonPoint(-58.24, -34.74);
        GeoJsonPoint q4 = new GeoJsonPoint(-58.27, -34.74);
        GeoJsonPolygon areaQuilmes = new GeoJsonPolygon(q1, q2, q3, q4, q1);

        GeoJsonPoint b1 = new GeoJsonPoint(-58.23, -34.75);
        GeoJsonPoint b2 = new GeoJsonPoint(-58.20, -34.75);
        GeoJsonPoint b3 = new GeoJsonPoint(-58.20, -34.78);
        GeoJsonPoint b4 = new GeoJsonPoint(-58.23, -34.78);
        GeoJsonPolygon areaBerazategui = new GeoJsonPolygon(b1, b2, b3, b4, b1);

        bera= new Ubicacion("Berazategui", 100, tipoUbicacion.SANTUARIO, areaBerazategui, "es bera");
        quilmes= new Ubicacion("Quilmes", 50, tipoUbicacion.CEMENTERIO, areaQuilmes,"es quilmes");

        quilmesPoint = new GeoJsonPoint(-58.2546, -34.7222);
        beraPoint = new GeoJsonPoint(-58.2132, -34.7618);

        uService.crear(bera);
        uService.crear(quilmes);

        mediumEnBera = new Medium("Naftita", 500, 5, bera, beraPoint);
        mediumEnBD = new Medium("Angus", 500, 50, bera, beraPoint);
        mediumEnQuilmes = new Medium("Oz", 500, 25, quilmes, quilmesPoint);
        mService.crear(mediumEnBD);
        mService.crear(mediumEnQuilmes);

        espirituLibre = new Espiritu(bera, tipoEspiritu.ANGELICAL, 20, "Ramon", beraPoint,"fuego");
        espirituConMediumEnBD = new Espiritu(bera, tipoEspiritu.DEMONIACO, 5, "Ignis", beraPoint,"f");
        espirituEnQuilmes = new Espiritu(quilmes,tipoEspiritu.DEMONIACO, 10, "Ghost", quilmesPoint,"s");
        espirituConMediumEnBD.setMedium(mediumEnBD);
        eService.crear(espirituConMediumEnBD);

        mediumAngus = new Medium ("Anguss", 1000,  500, bera, beraPoint);
        mediumMalcolm = new Medium ("Malcolm", 500, 5, bera, beraPoint);
        demonio = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 10, "demon", quilmesPoint,"s");
        angelito = new Espiritu(bera, tipoEspiritu.ANGELICAL, 5, "angel", beraPoint,"s");
        angel = new Espiritu(bera, tipoEspiritu.ANGELICAL, 20, "angel", beraPoint,"s");

        puntoSeguro = new GeoJsonPoint(10,10);
    }

    @AfterEach
    void cleanup() {
        tService.limpiarBaseDeDatos();
    }

    @Test
    void testCrearMedium() {
        mService.crear(mediumEnBera);
        assertNotNull(mediumEnBera.getId());
    }

    @Test
    void testRecuperarMedium() {
        var recuperado = mService.recuperar(mediumEnBD.getId());

        assertEquals(mediumEnBD.getId(), recuperado.getId());
        assertEquals(mediumEnBD.getNombre(), recuperado.getNombre());
        assertEquals(mediumEnBD.getMana(), recuperado.getMana());
    }

    @Test
    void testAcualizarMedium() {
        mediumEnBD.recuperarMana(100);

        mService.actualizar(mediumEnBD);

        var recuperado = mService.recuperar(mediumEnBD.getId());
        assertEquals(150, recuperado.getMana());
    }

    @Test
    void testEliminarMedium() {
        mService.eliminar(mediumEnQuilmes);

        assertEquals(1, mService.recuperarTodos().size());
    }

    @Test
    void testRecuperarTodosLosMediums() {
        assertEquals(2, mService.recuperarTodos().size());
        assertEquals("Angus", mService.recuperarTodos().getFirst().getNombre());
        assertEquals("Oz", mService.recuperarTodos().get(1).getNombre());
    }

    @Test
    void testEspiritusDevuelveLosEspiritusConectadosAlMediumDado() {
        espirituLibre.setMedium(mediumEnBD);
        eService.crear(espirituLibre);

        List<Espiritu> espiritusRecuperados  = mService.espiritus(mediumEnBD.getId());
        assertEquals(2,espiritusRecuperados.size());
    }

    @Test
    void alDescansarEnSantuarioIncrementaElManaYElNivelDeSusEspiritusAngelicales() {
        espirituLibre.setMedium(mediumEnBD);
        eService.crear(espirituLibre);

        mService.descansar(mediumEnBD.getId());

        Medium recuperado = mService.recuperar(mediumEnBD.getId());
        assertEquals(200,recuperado.getMana());

        List<Espiritu> espiritusRecuperados = eService.recuperarTodos(); //los recupera en orden
        assertEquals(2, espiritusRecuperados.size());
        assertEquals(5, espiritusRecuperados.getFirst().getNivelDeConexion());
        assertEquals(100, espiritusRecuperados.get(1).getNivelDeConexion());
    }

    @Test
    void alDescansarMediumConDemonioEnCementerioRecuperanManaYConexion(){
        espirituEnQuilmes.setMedium(mediumEnQuilmes);
        eService.crear(espirituEnQuilmes);

        mService.descansar(mediumEnQuilmes.getId());

        Medium recuperado = mService.recuperar(mediumEnQuilmes.getId());
        assertEquals(50,recuperado.getMana());

        Espiritu espirituRecuperado = eService.recuperar(espirituEnQuilmes.getId());
        assertEquals(60, espirituRecuperado.getNivelDeConexion());
    }

    @Test
    void testExorcizarConGenerador() {
        Medium mediumExorcista = new Medium("Exorcista", 1000, 100, bera);
        Espiritu angel1 = new Espiritu(bera, tipoEspiritu.ANGELICAL,20, "angel1");
        Espiritu angel2 = new Espiritu(bera, tipoEspiritu.ANGELICAL,20, "angel2");
        Espiritu angel3 = new Espiritu(bera, tipoEspiritu.ANGELICAL,0, "angel3");
        mService.crear(mediumExorcista);
        angel1.setMedium(mediumExorcista);
        angel2.setMedium(mediumExorcista);
        angel3.setMedium(mediumExorcista);
        eService.crear(angel1);
        eService.crear(angel2);
        eService.crear(angel3);

        Medium mediumPoseido = new Medium("Poseido", 500, 20, bera);
        Espiritu demonio1 = new Espiritu(bera, tipoEspiritu.DEMONIACO,20, "demonio1");
        Espiritu demonio2 = new Espiritu(bera, tipoEspiritu.DEMONIACO,20, "demonio2");
        mService.crear(mediumPoseido);
        demonio1.setMedium(mediumPoseido);
        demonio2.setMedium(mediumPoseido);
        eService.crear(demonio1);
        eService.crear(demonio2);

        GeneradorGlobal.setEstrategia(new GeneradorFijo(10));

        mService.exorcizar(mediumExorcista.getId(), mediumPoseido.getId());

        assertEquals(2, mService.espiritus(mediumExorcista.getId()).size());
        assertEquals(1, mService.espiritus(mediumPoseido.getId()).size());
        assertNull(eService.recuperar(demonio1.getId()).getMedium());
        assertNull(eService.recuperar(angel3.getId()).getMedium());

        GeneradorGlobal.reset();
    }

    @Test
    void alInvocarElManaDelMediumDisminuyeEn10Puntos() {
        eService.crear(espirituLibre);
        mService.invocar(mediumEnBD.getId(), espirituLibre.getId());
        Medium recuperado = mService.recuperar(mediumEnBD.getId());
        assertEquals(recuperado.getMana(), 40);
    }

    @Test
    void alInvocarElEspirituEstaEnLaMismaUbicacionQueElMedium() {
        espirituLibre.setUbicacion(bera);
        eService.crear(espirituLibre);
        Espiritu invocado = mService.invocar(mediumEnBD.getId(), espirituLibre.getId());
        Medium recuperado = mService.recuperar(mediumEnBD.getId());
        assertEquals(recuperado.getNombreUbicacion(), invocado.getNombreUbicacion());

    }

    @Test
    void moverMediumConEspiritusActualizaUbicacion() {
        uService.conectar(bera.getId(), quilmes.getId(), 30L);
        mService.crear(mediumAngus);

        angelito.setMedium(mediumAngus);
        angel.setMedium(mediumAngus);

        eService.crear(angelito);
        eService.crear(angel);

        mediumAngus.setCoordenada(puntoSeguro);

        mService.mover(mediumAngus.getId(), quilmesPoint.getX(),quilmesPoint.getY());

        Medium actualizado = mService.recuperar(mediumAngus.getId());
        Espiritu actualizadoAngelito = eService.recuperar(angelito.getId());
        Espiritu actualizadoAngel = eService.recuperar(angel.getId());

        assertEquals("Quilmes", actualizado.getUbicacion().getNombre());

        assertEquals("Quilmes", actualizadoAngelito.getUbicacion().getNombre());
        assertEquals("Quilmes", actualizadoAngel.getUbicacion().getNombre());
    }

    @Test
    void eliminarMediumInexistente() {
        mService.eliminar(mediumEnQuilmes);
        assertThrows(MediumInexistenteEnBDException.class, () -> {
            mService.eliminar(mediumEnQuilmes);
        });
    }

    @Test
    void recuperarMediumInexistente() {
        mService.eliminar(mediumEnQuilmes);
        assertThrows(MediumInexistenteEnBDException.class, () -> {
            mService.recuperar(mediumEnQuilmes.getId());
        });
    }

    @Test
    void actualizarMediumInexistente() {
        mService.eliminar(mediumEnQuilmes);
        mediumEnQuilmes.recuperarMana(100);
        assertThrows(MediumInexistenteEnBDException.class, () -> {
            mService.actualizar(mediumEnQuilmes);
        });
    }

    @Test
    void alHacerDescansarDeUnMediumInexistenteSeLanzaMediumInexistinteEnBDException() {
        assertThrows(InvalidDataAccessApiUsageException.class, () -> {
            mService.descansar(mediumEnBera.getId());
        });
    }

    @Test
    void espiritusDeUnMediumQueNoExisteLanzaMediumInexistenteEnBDException() {
        assertThrows(InvalidDataAccessApiUsageException.class, () -> {
            mService.espiritus(mediumEnBera.getId());
        });
    }

    @Test
    void exorcizarConUnExorcistaSinAngelesLanzaExorcistaSinAngelesException() {
        Medium mediumExorcista = new Medium("Exorcista", 1000, 100, bera);
        mService.crear(mediumExorcista);
        Medium mediumPoseido = new Medium("Poseido", 500, 20, bera);
        mService.crear(mediumPoseido);

        assertThrows(ExorcistaSinAngelesException.class, () -> {
            mService.exorcizar(mediumExorcista.getId(), mediumPoseido.getId());
        });
    }
      
    @Test
    void alInvocarUnEspirituConectadoLanzaEspirituNoEstaLibreException() {
        mediumEnBera.recuperarMana(10);
        mService.crear(mediumEnBera);
        assertThrows(EspirituNoEstaLibreException.class, () -> {
            mService.invocar(mediumEnBera.getId(), espirituConMediumEnBD.getId());
        });
    }
  
    @Test
    void alInvocarUnEspirituSinManaSuficienteNoDisminuye() {
        mService.crear(mediumEnBera);
        eService.crear(espirituLibre);

        mService.invocar(mediumEnBera.getId(), espirituLibre.getId());

        Medium recuperado = mService.recuperar(mediumEnBera.getId());
        assertEquals(5, recuperado.getMana());
    }

    @Test
    void noPuedeInvocarseAngelEnCementerioYDemonioEnSantuario(){
        eService.crear(espirituLibre);
        eService.crear(espirituEnQuilmes);

        assertThrows(EspirituNoPuedeSerInvocadoException.class, () ->{
            mediumEnQuilmes.invocar(espirituLibre);
        });

        assertThrows(EspirituNoPuedeSerInvocadoException.class, () ->{
            mediumEnBD.invocar(espirituEnQuilmes);
        });
    }

    @Test
    void seInvocaEspirituDemoniacoEnCementerio(){
        eService.crear(espirituEnQuilmes);
        mediumEnQuilmes.invocar(espirituEnQuilmes);

        assertEquals(mediumEnQuilmes.getUbicacion(),espirituEnQuilmes.getUbicacion());
    }

    @Test
    void exorcizarConMediumDeDiferenteUbicacionLanzaException() {
        Medium mediumExorcista = new Medium("Exorcista", 1000, 100, quilmes);
        mService.crear(mediumExorcista);
        Medium mediumPoseido = new Medium("Poseido", 500, 20, bera);
        mService.crear(mediumPoseido);

        assertThrows(ExorcistaSinAngelesException.class, () -> {
            mService.exorcizar(mediumExorcista.getId(), mediumPoseido.getId());
        });
    }

    @Test
    void testExorcizarConGeneradorNoFuncionaConDistintaUbicacion() {

        assertThrows(ExorcistaConDistintaUbicacionException.class, () -> {
            Medium mediumExorcista = new Medium("Exorcista", 1000, 100, quilmes);
            Espiritu angel1 = new Espiritu(quilmes, tipoEspiritu.ANGELICAL,20, "angel1");
            Espiritu angel2 = new Espiritu(quilmes, tipoEspiritu.ANGELICAL,20, "angel2");
            Espiritu angel3 = new Espiritu(quilmes, tipoEspiritu.ANGELICAL,0, "angel3");
            mService.crear(mediumExorcista);
            angel1.setMedium(mediumExorcista);
            angel2.setMedium(mediumExorcista);
            angel3.setMedium(mediumExorcista);
            eService.crear(angel1);
            eService.crear(angel2);
            eService.crear(angel3);

            Medium mediumPoseido = new Medium("Poseido", 500, 20, bera);
            Espiritu demonio1 = new Espiritu(bera, tipoEspiritu.DEMONIACO,20, "demonio1");
            Espiritu demonio2 = new Espiritu(bera, tipoEspiritu.DEMONIACO,20, "demonio2");
            mService.crear(mediumPoseido);
            demonio1.setMedium(mediumPoseido);
            demonio2.setMedium(mediumPoseido);
            eService.crear(demonio1);
            eService.crear(demonio2);

            GeneradorGlobal.setEstrategia(new GeneradorFijo(10));

            mService.exorcizar(mediumExorcista.getId(), mediumPoseido.getId());

            assertEquals(2, mService.espiritus(mediumExorcista.getId()).size());
            assertEquals(1, mService.espiritus(mediumPoseido.getId()).size());
            assertNull(eService.recuperar(demonio1.getId()).getMedium());
            assertNull(eService.recuperar(angel3.getId()).getMedium());

            GeneradorGlobal.reset();
        });

    }

    @Test
    void mediumSinUbicacionNoPersistible() {
        mediumMalcolm.setUbicacion(null);

        assertThrows(DataIntegrityViolationException.class, () ->
                mService.crear(mediumMalcolm)
        );
    }

    @Test
    void mediumConNombreNuloNoPersistible() {
        mediumMalcolm.setNombre(null);
        assertThrows(DataIntegrityViolationException.class, () ->
                mService.crear(mediumMalcolm)
        );
    }

    @Test
    void mediumConManaNegativaNoPersistible() {
        mediumMalcolm.setMana(-10);
        assertThrows(DataIntegrityViolationException.class, () ->
                mService.crear(mediumMalcolm)
        );
    }

    @Test
    void alMoverseMediumPierdeMana(){
        mediumEnQuilmes.setCoordenada(puntoSeguro);
        uService.conectar(quilmes.getId(), bera.getId(), 20L);
        mService.mover(mediumEnQuilmes.getId(),beraPoint.getX(),beraPoint.getY());
        Medium mediumActualizado = mService.recuperar(mediumEnQuilmes.getId());

        assertEquals(5,mediumActualizado.getMana());
    }

    @Test
    void alMoverseAUbicacionNoConectadaLanzaException(){
        mediumEnQuilmes.setCoordenada(puntoSeguro);
        assertThrows(UbicacionLejanaException.class, () ->
            mService.mover(mediumEnQuilmes.getId(), beraPoint.getX(),beraPoint.getY()));
    }

    @Test
    void alMoverseSiSeQuedaSinManaSeElimina(){
        mediumEnQuilmes.setCoordenada(puntoSeguro);
        uService.conectar(quilmes.getId(), bera.getId(), 25L);
        mService.mover(mediumEnQuilmes.getId(),beraPoint.getX(),beraPoint.getY());
        assertThrows(MediumInexistenteEnBDException.class, () -> {
            mService.recuperar(mediumEnQuilmes.getId());
        });
    }

    @Test
    void alInvocarEspirituQuedaEnMismaCoordenada(){
        GeoJsonPoint puntoCercano = new GeoJsonPoint(-58.27, -34.71);
        espirituEnQuilmes.setCoordenada(puntoCercano);
        mediumEnQuilmes.setCoordenada(quilmesPoint);

        eService.crear(espirituEnQuilmes);

        mService.invocar(mediumEnQuilmes.getId(),espirituEnQuilmes.getId());

        Espiritu espirituRecuperado = eService.recuperar(espirituEnQuilmes.getId());

        assertEquals(mediumEnQuilmes.getCoordenada(), espirituRecuperado.getCoordenada());
    }

    @Test
    void alInvocarEspirituLejanoLanzaException(){
        GeoJsonPoint puntoLejano = new GeoJsonPoint(-78.27, -74.71);
        espirituEnQuilmes.setCoordenada(puntoLejano);
        mediumEnQuilmes.setCoordenada(quilmesPoint);

        eService.crear(espirituEnQuilmes);

        assertThrows(EspirituLejanoException.class, () -> {
            mService.invocar(mediumEnQuilmes.getId(), espirituEnQuilmes.getId());
        });
    }

    @Test
    void sePuedeMoverMenosDe30Km(){
        beraPoint = new GeoJsonPoint(-58.2132, -34.7618);
        uService.conectar(quilmes.getId(), bera.getId(), 10L);
        mService.mover(mediumEnQuilmes.getId(),-58.2132, -34.7618);
        Medium mediumRecuperado = mService.recuperar(mediumEnQuilmes.getId());

        assertEquals(mediumRecuperado.getCoordenada(),beraPoint);
    }

    @Test
    void noSePuedeMoverMasDe30Km(){
        GeoJsonPoint t1 = new GeoJsonPoint(139.70, 35.65);
        GeoJsonPoint t2 = new GeoJsonPoint(139.80, 35.65);
        GeoJsonPoint t3 = new GeoJsonPoint(139.80, 35.75);
        GeoJsonPoint t4 = new GeoJsonPoint(139.70, 35.75);
        GeoJsonPolygon areaTokio = new GeoJsonPolygon(t1, t2, t3, t4, t1);

        Ubicacion tokio = new Ubicacion("Tokio", 70, tipoUbicacion.SANTUARIO, areaTokio, "es tokio");

        uService.crear(tokio);
        beraPoint = new GeoJsonPoint(-58.2132, -34.7618);
        uService.conectar(quilmes.getId(), tokio.getId(), 10L);
        assertThrows(MediumLejanoException.class, () -> {
            mService.mover(mediumEnQuilmes.getId(),139.7514, 35.6895);
        });
    }
}

