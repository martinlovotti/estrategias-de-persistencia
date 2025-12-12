package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.excepciones.NivelDeConexionMaximoException;
import ar.edu.unq.epersgeist.persistencia.dao.excepciones.EspirituInexistenteEnBDException;
import ar.edu.unq.epersgeist.persistencia.dao.jdbc.JDBCEspirituDAO;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EspirituServiceImplTest {
    private JDBCEspirituDAO dao;
    private EspirituService service;
    private Espiritu espiritu;
    private Espiritu espiritu2;
    private Espiritu espiritu3;
    private Espiritu espirituMax;
    private Medium medium;

    @BeforeEach
    void setUp() {
        // Inicializa el DAO antes de cada test
        dao = new JDBCEspirituDAO();
        service = new EspirituServiceImpl(dao);
        espiritu = new Espiritu("Fuego", 5, "Ignis");
        espiritu2 = new Espiritu("Agua", 3, "Aqua");
        espiritu3 = new Espiritu("Planta", 4, "Flora");
        espirituMax = new Espiritu("Electrico", 100, "Electron");
        medium = new Medium ("pepita",  500, 400);
    }

    @Test
    void alGuardarYLuegoRecuperarSeObtieneObjetosSimilares() {
        espiritu = service.crear(espiritu);
        //Los espiritus son iguales
        var otroEspiritu = service.recuperar(espiritu.getId());
        assertEquals(espiritu.getNombre(), otroEspiritu.getNombre());
        assertEquals(espiritu.getId(), otroEspiritu.getId());
        assertEquals(espiritu.getNivelDeConexion(), otroEspiritu.getNivelDeConexion());
        assertEquals(espiritu.getTipo(), otroEspiritu.getTipo());
        //Pero no son el mismo objeto 🙁
        //A esto nos referimos con "perdida de identidad"
        Assertions.assertNotEquals(espiritu, otroEspiritu);
        service.eliminar(espiritu.getId());
    }

    @Test
    void testRecuperarTodosDevuelveTodosLosEspiritusOrdenados() {
        service.crear(espiritu);
        service.crear(espiritu2);
        service.crear(espiritu3);
        List<Espiritu> espiritus = service.recuperarTodos();

        // Verificamos que se recuperaron todos
        assertEquals(3, espiritus.size());

        // Verificamos que están ordenados alfabéticamente por nombre
        assertEquals("Aqua", espiritus.get(0).getNombre());
        assertEquals("Flora", espiritus.get(1).getNombre());
        assertEquals("Ignis", espiritus.get(2).getNombre());

        assertEquals("Agua", espiritus.get(0).getTipo());
        assertEquals(3, espiritus.get(0).getNivelDeConexion());

        service.eliminar(espiritu.getId());
        service.eliminar(espiritu2.getId());
        service.eliminar(espiritu3.getId());
    }

    @Test
    void actualizarDevuelveElEspirituActualizadoConConexionAumentada() {
        service.crear(espiritu);
        assertEquals(espiritu.getNivelDeConexion(), 5);

        service.conectar(espiritu.getId(), medium);

        espiritu = service.recuperar(espiritu.getId());

        assertEquals(espiritu.getNivelDeConexion(), 15);

        service.eliminar(espiritu.getId());
    }

    @Test
    void eliminarEliminaElEspiritu() {
        service.crear(espiritu);

        service.eliminar(espiritu.getId());
        List<Espiritu> espiritus = service.recuperarTodos();

        assertEquals(espiritus.toArray().length, 0);

    }

    @Test
    void alConectarUnMediumConUnEspirituLoIncluyeEnSuLista() {
        espiritu = service.crear(espiritu);
        assertEquals(espiritu.getNivelDeConexion(), 5);
        //System.out.println("Espiritus que conoce antes de conectar: " + medium.getEspiritus());

        service.conectar(espiritu.getId(), medium);

        //System.out.println("Espiritus que conoce despues de conectar: " + medium.getEspiritus());
        assertEquals(medium.getEspiritus().size(),1);

        service.eliminar(espiritu.getId());
    }

    @Test
    void alConectarUnMediumConUnEspirituConNivelMaximoNoAumentaSuNivel() {
        espiritu = service.crear(espirituMax);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            service.conectar(espiritu.getId(), medium);
        });
        System.out.println("Excepción capturada: " + ex.getMessage());

        assertEquals(espiritu.getNivelDeConexion(), 100);

        service.eliminar(espiritu.getId());
    }

    //--------------------------CASOS No tan felices
    @Test
    void actualizarEspirituInexistenteEnDB() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            service.actualizar(espiritu); });
        System.out.println("Excepción capturada: " + ex.getMessage());
    }

    @Test
    void crearEspirituYAExistenteEnDB() {
        service.crear(espiritu);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            service.crear(espiritu); });
        System.out.println("Excepción capturada: " + ex.getMessage());
        service.eliminar(espiritu.getId());
    }

    @Test
    void eliminarEspirituInexistente() {
        service.crear(espiritu);
        service.eliminar(espiritu.getId());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            service.eliminar(espiritu.getId()); });
        System.out.println("Excepción capturada: " + ex.getMessage());

    }

    @Test
    void recuperarEspirituInexistente() {
        service.crear(espiritu);
        service.eliminar(espiritu.getId());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            service.recuperar(espiritu.getId()); });
        System.out.println("Excepción capturada: " + ex.getMessage());

    }

    @Test
    void testRecuperarTodosNODevuelveTodosLosEspiritusOrdenados() {
        service.crear(espiritu);
        service.crear(espiritu2);
        service.crear(espiritu3);
        List<Espiritu> espiritus = service.recuperarTodos();

        assertNotEquals("Flora", espiritus.get(0).getNombre());

        service.eliminar(espiritu.getId());
        service.eliminar(espiritu2.getId());
        service.eliminar(espiritu3.getId());
    }


}