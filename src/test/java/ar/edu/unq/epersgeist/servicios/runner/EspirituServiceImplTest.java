package ar.edu.unq.epersgeist.servicios.runner;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituDominanteNoPuedeSerDominado;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituFueraDeRangoException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnBDException;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.impl.*;
import ar.edu.unq.epersgeist.modelo.excepciones.EspirituNoEstaLibreODiferenteUbicacion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.transaction.TransactionSystemException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class EspirituServiceImplTest {
    @Autowired
    private EspirituService service;
    @Autowired
    private TestService testService;
    @Autowired
    private MediumService serviceMedium;
    @Autowired
    private UbicacionService serviceUbicacion;

    private Espiritu e;
    private Espiritu e2;
    private Espiritu e3;
    private Medium m;
    private Ubicacion berazategui;
    private Ubicacion quilmes;
    private List<Espiritu> espiritus;
    private GeoJsonPoint obeliscoPoint;
    private GeoJsonPoint quilmesPoint;
    private GeoJsonPoint beraPoint;
    private GeoJsonPoint bernalPoint;


    @BeforeEach
    void prepare() {
        obeliscoPoint = new GeoJsonPoint(-58.3816, -34.6037);
        quilmesPoint = new GeoJsonPoint(-58.2546, -34.7222);
        beraPoint = new GeoJsonPoint(-58.2132, -34.7618);
        bernalPoint = new GeoJsonPoint(-58.2801, -34.7088);

        quilmes = new Ubicacion("quilmes", 10,tipoUbicacion.CEMENTERIO);
        berazategui = new Ubicacion("berazategui",10,tipoUbicacion.CEMENTERIO);
        e = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "Ignis", quilmesPoint, "fuego");
        e2 = new Espiritu(berazategui, tipoEspiritu.ANGELICAL, 5, "Ramon", bernalPoint, "aire");
        e3 = new Espiritu(berazategui,tipoEspiritu.DEMONIACO,99, "No Deberia estar Aqui", beraPoint, "nada");
        m = new Medium("gordoMedium", 500,  20, quilmes, quilmesPoint);
        espiritus = new ArrayList<Espiritu>();
    }

    @AfterEach
    void borrarTodo(){
        testService.limpiarBaseDeDatos();
    }

    @Test
    void guardarEnES(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        Espiritu espiritu = service.crear(e);
        assertNotNull(espiritu.getId());
    }

    @Test
    void recuperarConES(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        Espiritu espiritu = service.crear(e);
        Espiritu recuperado = service.recuperar(espiritu.getId());
        assertEquals( 5,recuperado.getNivelDeConexion());
    }

    @Test
    void eliminarConEs(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        Espiritu espiritu = service.crear(e);
        service.eliminar(espiritu.getId());
        assertEquals(0, service.recuperarTodos().size());
    }


    @Test
    void actualizarConES(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        Espiritu espiritu = service.crear(e);
        espiritu.setNombre("pepe");
        service.actualizar(espiritu);
        Espiritu recuperado = service.recuperar(espiritu.getId());
        assertNotNull(recuperado, "El espíritu recuperado no debe ser nulo");
        assertEquals("pepe", recuperado.getNombre(), "El nombre debe haberse actualizado en SQL y Elastic");
    }
/**
    @Test
    void busquedaDescripcion(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        //e = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "Ignis", quilmesPoint, "fuego");
        service.crear(e);
        assertEquals(1, service.contieneDescripcion("fuego").size());
    }

    @Test
    void busquedaDescripcionExacta() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);

        Espiritu esp = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "Ignis", quilmesPoint, "elchiqui");
        service.crear(esp);

        assertEquals(1, service.descripcionExacta("elchiqui").size());
    }

    @Test
    void busquedaDescripcionContieneDos() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);

        Espiritu esp = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "TAPIA", quilmesPoint, "el chiqui tapia ciudadano ejemplar");
        service.crear(esp);

        assertEquals(1, service.descripcionContieneDos("ciudadano", "ejemplar").size());
    }

    @Test
    void busquedaDescripcionContieneUno() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);

        Espiritu esp = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "TAPIA", quilmesPoint, "el chiqui tapia ciudadano ejemplar");
        service.crear(esp);

        assertEquals(1, service.descripcionContieneUno("tapia", "agua").size());
    }

    @Test
    void busquedaDescripcionFraseExacta() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);

        Espiritu esp = new Espiritu(quilmes, tipoEspiritu.DEMONIACO, 5, "AFA", quilmesPoint, "2 grupos de 15");
        service.crear(esp);

        assertEquals(1, service.descripcionFraseExacta("2 grupos de 15").size());
    }
*/
    //------------------------------------CASOS FELICES
    @Test
    void seGuardaYTieneID(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        service.crear(e);
        assertNotNull(e.getId());
    }

    @Test
    void recuperoEspiritu(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        service.crear(e);
        e2 = service.recuperar(e.getId());
        assertEquals("Ignis", e.getNombre());

    }

    @Test
    void actualizoEspiritu(){
        serviceUbicacion.crear(quilmes);
        service.crear(e);
        e.fortalecerConexion(20);
        service.actualizar(e);
        assertEquals(9, e.getNivelDeConexion());
    }

    @Test
    void eliminarEspiritu(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        service.crear(e);
        Long id = e.getId();
        service.eliminar(e.getId());
        assertEquals(0, service.recuperarTodos().size());
    }

    @Test
    void recuperoTodos() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        service.crear(e);
        service.crear(e2);
        assertEquals(2, service.recuperarTodos().size());
        assertEquals("Ignis", service.recuperarTodos().get(0).getNombre());
    }

    @Test
    void conectarEspiritu(){
        serviceUbicacion.crear(quilmes);
        service.crear(e);
        serviceMedium.crear(m);
        service.conectar(e.getId(), m.getId());
        Espiritu recuperado = service.recuperar(e.getId());
        assertEquals(9, recuperado.getNivelDeConexion());
    }

    @Test
    void getDemoniacos(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        service.crear(e); //DEMONIACO
        service.crear(e2); //ANGELICAL
        Sort.Direction d = Sort.Direction.ASC;
        assertEquals(1, service.espiritusDemoniacos(d,1,10).size());
    }

    //---------------------------------CASOS NO TAN FELICES
    @Test
    void eliminarEspirituInexistente() {
        serviceUbicacion.crear(quilmes);
        service.crear(e);
        service.eliminar(e.getId());
        assertThrows(EspirituInexistenteEnBDException.class, () -> {
            service.recuperar(e.getId());
        });
    }

    @Test
    void recuperarEspirituInexistente() {
        assertThrows(EspirituInexistenteEnBDException.class, () -> {
            service.recuperar(99999L);
        });
    }

    @Test
    void getDemoniacosNoFeliz(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        service.crear(e); //DEMONIACO
        service.crear(e2); //ANGELICAL
        // Usando Sort.Direction de Spring
        Sort.Direction d = Sort.Direction.ASC;
        // pido página 2 con 10 resultados y no hay nada, aunque posea un demoniaco en la base
        assertEquals(0, service.espiritusDemoniacos(d,2,10).size());
    }

    @Test
    void conectarEspirituNoEstaEnLaMismaUbicacion(){
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);
        service.crear(e2);
        serviceMedium.crear(m);
        assertThrows(EspirituNoEstaLibreODiferenteUbicacion.class, () -> {
            service.conectar(e2.getId(), m.getId());
        });
    }

    @Test
    void espirituConNivelNoPersistible(){
        serviceUbicacion.crear(berazategui);
        e3.setNivelDeConexion(999);
        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> service.crear(e3) // e3 tiene nivelDeConexion fuera de rango

        );
    }

    @Test
    void espirituConNombreNuloNoPersistible() {
        serviceUbicacion.crear(berazategui);

        e3.setNombre(null); // nombre no puede ser null
        TransactionSystemException exception = assertThrows(
                TransactionSystemException.class,
                () -> service.crear(e3)
        );
    }

    @Test
    void espirituSinUbicacionNoPersistible() {
        e3.setUbicacion(null);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> service.crear(e3)
        );
    }

    @Test
    void espirituPuedeDominarAOtro() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);

        service.crear(e);   // Ignis (dominante)
        service.crear(e2);  // Ramon (a dominar)

        service.dominar(e.getId(), e2.getId());

        Espiritu dominante = service.recuperar(e.getId());
        Espiritu dominado = service.recuperar(e2.getId());

        assertEquals(dominante.getId(), dominado.getDominador().getId());
    }

    @Test
    void noPuedeDominarPorEnergiaAlta() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);

        e.setNivelDeConexion(10); // dominante, energía válida
        e2.setNivelDeConexion(99); // a dominar, energía demasiado alta

        service.crear(e);
        service.crear(e2);

        assertThrows(EspirituDominanteNoPuedeSerDominado.class, () -> {
            service.dominar(e.getId(), e2.getId());
        });
    }

    @Test
    void noPuedeDominarPorFueraDeRango() {
        serviceUbicacion.crear(quilmes);
        serviceUbicacion.crear(berazategui);

        service.crear(e);
        service.crear(e3);

        assertThrows(EspirituFueraDeRangoException.class, () -> {
            service.dominar(e.getId(), e3.getId());
        });
    }

}
