package ar.edu.unq.epersgeist.servicios.runner;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionYaExisteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.UbicacionesNoConectadasException;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.impl.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class UbicacionServiceimplTest {
    private Ubicacion quilmes;
    private Ubicacion bernal;
    private Ubicacion avellaneda;
    private Ubicacion berazategui;
    private Ubicacion u2;
    private Espiritu e1;
    private Espiritu e2;
    private Medium m1;
    private Medium m2;
    private Medium m3;

    @Autowired
    private UbicacionService service;
    @Autowired
    private TestService testService;
    @Autowired
    private EspirituService espirituService;
    @Autowired
    private MediumService mediumService;

    @BeforeEach
    void prepare(){
        quilmes = new Ubicacion("quilmes", 50, tipoUbicacion.CEMENTERIO);
        bernal = new Ubicacion("bernal", 30, tipoUbicacion.CEMENTERIO);
        avellaneda = new Ubicacion("avellaneda", 100, tipoUbicacion.SANTUARIO);
        berazategui = new Ubicacion("berazategui", 100, tipoUbicacion.SANTUARIO);

        e1 = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "Ignis");
        e2 = new Espiritu(quilmes, tipoEspiritu.ANGELICAL, 5, "Ramon");

        m1 = new Medium("juan", 500, 50, quilmes);
        m2 = new Medium("jose", 500, 50, avellaneda);
        m3 = new Medium("pepe", 500, 50, quilmes);
    }

    @AfterEach
    void borrarTodo(){
        testService.limpiarBaseDeDatos();
    }

    @Test
    void seCreaUbicacionConIdYNombre(){
        service.crear(quilmes);
        assertEquals("quilmes", quilmes.getNombre());
        assertNotNull(quilmes.getId());
    }

    @Test
    void noSePuedeCrearUbicacionConNombreDuplicado() {
        service.crear(quilmes);
        Ubicacion duplicada = new Ubicacion("quilmes");
        assertThrows(UbicacionYaExisteEnBDException.class, () -> service.crear(duplicada));
    }

    @Test
    void seRecuperaUbicacionCorrectamente(){
        service.crear(quilmes);
        u2 = service.recuperar(quilmes.getId());
        assertEquals("quilmes", u2.getNombre());
        assertEquals(quilmes.getId(),u2.getId());
    }

    @Test
    void noSeRecuperaUbicacionInexistente() {
        assertThrows(UbicacionInexistenteEnBDException.class,
                () -> service.recuperar(7777L));
    }

    @Test
    void seActualizaUbicacionConOtroNombre(){
        service.crear(quilmes);
        Long id = quilmes.getId();
        quilmes.setNombre("avellaneda");

        assertEquals("quilmes", service.recuperar(id).getNombre());

        service.actualizar(quilmes);
        Ubicacion ubicacionNueva = service.recuperar(id);

        assertEquals("avellaneda",ubicacionNueva.getNombre());
    }

    @Test
    void noSeCambiaElNombreSinActualizar(){
        service.crear(quilmes);
        Long id = quilmes.getId();
        assertEquals("quilmes",quilmes.getNombre());
        quilmes.setNombre("avellaneda");
        assertNotEquals("avellaneda", service.recuperar(id).getNombre());
    }

    @Test
    void noSeActualizaUbicacionInexistente() {
        service.crear(bernal);
        service.eliminar(bernal.getId());
        assertThrows(UbicacionInexistenteEnBDException.class,
                () -> service.actualizar(bernal));
    }

    @Test
    void seRecuperanTodasLasUbicaciones(){
        service.crear(quilmes);
        service.crear(bernal);
        service.crear(avellaneda);
        List<Ubicacion> ubicaciones = service.recuperarTodos();
        assertEquals(3,ubicaciones.size());
    }

    @Test
    void seEliminaLaUbicacion(){
        service.crear(bernal);
        assertEquals(1,service.recuperarTodos().size());
        service.eliminar(bernal.getId());
        assertEquals(0,service.recuperarTodos().size());
    }

    @Test
    void noSeEliminaUbicacionInexistente() {
        assertThrows(UbicacionInexistenteEnBDException.class,
                () -> service.eliminar(7777L));
    }

    @Test
    void espiritusEnUbicacion() {
        service.crear(quilmes);
        e1.setUbicacion(quilmes);
        e2.setUbicacion(quilmes);
        espirituService.crear(e1);
        espirituService.crear(e2);

        List <Espiritu> espiritus = service.espiritusEn(quilmes.getId());
        assertEquals(2, espiritus.size());
    }

    @Test
    void traeLosMediumSinEspiritusEn(){
        service.crear(avellaneda);
        service.crear(quilmes);
        mediumService.crear(m1);
        mediumService.crear(m2);
        mediumService.crear(m3);
        espirituService.crear(e1);
        espirituService.crear(e2);

        espirituService.conectar(e1.getId(), m1.getId());

        assertEquals(1,service.mediumsSinEspiritusEn(quilmes.getId()).size());
        assertEquals(1,service.mediumsSinEspiritusEn(avellaneda.getId()).size());
    }

    @Test
    void noHayMediumSinEspiritusEn(){
        service.crear(quilmes);
        mediumService.crear(m1);
        mediumService.crear(m3);
        espirituService.crear(e1);
        espirituService.crear(e2);
        espirituService.conectar(e1.getId(), m1.getId());
        espirituService.conectar(e2.getId(), m3.getId());

        assertEquals(0,service.mediumsSinEspiritusEn(quilmes.getId()).size());
    }

    @Test
    void noSePuedeCrearUbicacionConNombreNulo() {
        quilmes.setNombre(null);

        assertThrows(Exception.class, () -> service.crear(quilmes));
    }

    @Test
    void noSePuedeCrearUbicacionConTipoNulo() {
        quilmes.setTipo(null);

        assertThrows(Exception.class, () -> service.crear(quilmes));
    }

    @Test
    void noSePuedeCrearUbicacionConEnergiaNula() {
        quilmes.setEnergia(null);

        assertThrows(Exception.class, () -> service.crear(quilmes));
    }

    @Test
    void testConectar() {
        service.crear(quilmes);
        service.crear(bernal);
        service.crear(avellaneda);
        service.crear(berazategui);
        service.conectar(quilmes.getId(), bernal.getId(), 30L);
        service.conectar(quilmes.getId(), avellaneda.getId(), 30L);
        service.conectar(quilmes.getId(), berazategui.getId(), 30L);

        Ubicacion origenRecuperada = service.recuperar(quilmes.getId());

        assertEquals(3, origenRecuperada.getConexiones().size());
    }

    @Test
    void conectarConCostoManaAltoLanzaIllegalArgumentException() {
        service.crear(quilmes);
        service.crear(bernal);

        assertThrows(IllegalArgumentException.class, () ->
                service.conectar(quilmes.getId(), bernal.getId(), 120L));
    }

    @Test
    void conectarConCostoManaNegativoLanzaIllegalArgumentException() {
        service.crear(quilmes);
        service.crear(bernal);

        assertThrows(IllegalArgumentException.class, () ->
                service.conectar(quilmes.getId(), bernal.getId(), -10L));
    }

    @Test
    void testUbicacionesSobrecargadas() {
        service.crear(berazategui);
        service.crear(bernal);
        service.crear(avellaneda);

        assertEquals(2, service.ubicacionesSobrecargadas(50).size());
    }

    @Test
    void testUbicacionesSobrecargadasSinUbicaciones() {
        assertEquals(0, service.ubicacionesSobrecargadas(50).size());
    }

    @Test
    void conectarConUbicacionInexistentesLanzaUbicacionInexistenteEnBDException() {
        service.crear(quilmes);
        assertThrows(UbicacionInexistenteEnBDException.class, () ->
                service.conectar(quilmes.getId(), 1000000L, 30L));
    }

    @Test
    void testEstanConectadasPorUnSoloSalto() {
        service.crear(quilmes);
        service.crear(berazategui);

        service.conectar(quilmes.getId(), berazategui.getId(), 50L);

        assertTrue(service.estanConectadas(quilmes.getId(), berazategui.getId()));
    }

    @Test
    void testEstanConectadasPorMasDeUnSalto() {
        service.crear(quilmes);
        service.crear(berazategui);
        service.crear(bernal);

        service.conectar(berazategui.getId(), quilmes.getId(), 50L);
        service.conectar(quilmes.getId(), bernal.getId(), 50L);

        assertFalse(service.estanConectadas(berazategui.getId(), bernal.getId()));
    }

    @Test
    void estanConectadasDeUbicacionInexistenteLanzaUbicacionInexistenteEnBDException() {
        service.crear(quilmes);
        assertThrows(UbicacionInexistenteEnBDException.class, () ->
                service.estanConectadas(quilmes.getId(), 1000000L));
        assertThrows(UbicacionInexistenteEnBDException.class, () ->
                service.estanConectadas(1000000L, quilmes.getId()));
    }

    @Test
    void caminoMasCortoDevuelveElCaminoMasCortoAlDestino() {
        service.crear(quilmes);
        service.crear(bernal);
        service.crear(avellaneda);
        service.crear(berazategui);
        service.conectar(berazategui.getId(), quilmes.getId(), 20L);
        service.conectar(berazategui.getId(), bernal.getId(), 20L);
        service.conectar(quilmes.getId(), bernal.getId(), 30L);
        service.conectar(bernal.getId(), avellaneda.getId(), 30L);

        List<Ubicacion> caminoCorto = service.caminoMasCorto(berazategui.getId(), avellaneda.getId());

        assertEquals(3, caminoCorto.size());
        assertEquals("berazategui", caminoCorto.getFirst().getNombre());
        assertEquals("bernal", caminoCorto.get(1).getNombre());
        assertEquals("avellaneda", caminoCorto.get(2).getNombre());
    }

    @Test
    void caminoMasRentableDevuelveElCaminoMasRentableAlDestino() {
        service.crear(quilmes);
        service.crear(bernal);
        service.crear(avellaneda);
        service.crear(berazategui);

        service.conectar(berazategui.getId(), quilmes.getId(), 20L);
        service.conectar(berazategui.getId(), bernal.getId(), 100L);
        service.conectar(quilmes.getId(), bernal.getId(), 30L);
        service.conectar(bernal.getId(), avellaneda.getId(), 30L);

        List<Ubicacion> caminoRentable = service.caminoMasRentable(berazategui.getId(), avellaneda.getId());

        System.out.println(caminoRentable);
        assertEquals(4, caminoRentable.size());
        assertEquals("berazategui", caminoRentable.getFirst().getNombre());
        assertEquals("quilmes", caminoRentable.get(1).getNombre());
        assertEquals("bernal", caminoRentable.get(2).getNombre());
        assertEquals("avellaneda", caminoRentable.get(3).getNombre());

    }

    @Test
    void caminoMasCortoSinConexionDevuelveUbicacionesNoConectadasException() {
        service.crear(quilmes);
        service.crear(bernal);

        assertThrows(UbicacionesNoConectadasException.class, () ->
                service.caminoMasCorto(quilmes.getId(), bernal.getId()));
    }

    @Test
    void caminoMasRentableSinConexionDevuelveUbicacionesNoConectadasException() {
        service.crear(quilmes);
        service.crear(bernal);

        assertThrows(UbicacionesNoConectadasException.class, () ->
                service.caminoMasRentable(quilmes.getId(), bernal.getId()));
    }

}
