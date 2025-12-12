package ar.edu.unq.epersgeist.persistencia.dao.jdbc;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JDBCEspirituDAOTest {

    private JDBCEspirituDAO dao;
    private Espiritu espiritu;
    private Espiritu espiritu2;
    private Espiritu espiritu3;
    private Medium medium;

    @BeforeEach
    void setUp() {
        dao = new JDBCEspirituDAO();
        espiritu = new Espiritu("Fuego", 5, "Ignis");
        espiritu2 = new Espiritu("Agua", 3, "Aqua");
        espiritu3 = new Espiritu("Planta", 4, "Flora");
        medium = new Medium ("pepita",  500, 400);
    }

    //--------------------------CASOS FELICES
    @Test
    void alGuardarYLuegoRecuperarSeObtieneObjetosSimilares() {
        espiritu = dao.crear(espiritu);
        var otroEspiritu = dao.recuperar(espiritu.getId());

        assertEquals(espiritu.getNombre(), otroEspiritu.getNombre());
        assertEquals(espiritu.getId(), otroEspiritu.getId());
        assertEquals(espiritu.getNivelDeConexion(), otroEspiritu.getNivelDeConexion());
        assertEquals(espiritu.getTipo(), otroEspiritu.getTipo());
        Assertions.assertNotEquals(espiritu, otroEspiritu);

        dao.eliminar(espiritu.getId());
    }

    @Test
    void testRecuperarTodosDevuelveTodosLosEspiritusOrdenados() {
        dao.crear(espiritu);
        dao.crear(espiritu2);
        dao.crear(espiritu3);
        List<Espiritu> espiritus = dao.recuperarTodos();

        assertEquals(3, espiritus.size());

        assertEquals("Aqua", espiritus.get(0).getNombre());
        assertEquals("Flora", espiritus.get(1).getNombre());
        assertEquals("Ignis", espiritus.get(2).getNombre());

        assertEquals("Agua", espiritus.get(0).getTipo());
        assertEquals(3, espiritus.get(0).getNivelDeConexion());

        dao.eliminar(espiritu.getId());
        dao.eliminar(espiritu2.getId());
        dao.eliminar(espiritu3.getId());
    }

    @Test
    void actualizarDevuelveElEspirituActualizadoConConexionAumentada() {
        dao.crear(espiritu);
        assertEquals(espiritu.getNivelDeConexion(), 5);

        espiritu.aumentarConexion(medium);

        dao.actualizar(espiritu);
        espiritu = dao.recuperar(espiritu.getId());

        assertEquals(15,espiritu.getNivelDeConexion());

        dao.eliminar(espiritu.getId());
    }

    @Test
    void eliminarEliminaElEspiritu() {
        dao.crear(espiritu);

        dao.eliminar(espiritu.getId());
        List<Espiritu> espiritus = dao.recuperarTodos();

        assertEquals( 0, espiritus.toArray().length);
    }

    //--------------------------CASOS No tan felices
    @Test
    void actualizarEspirituInexistenteEnDB() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            dao.actualizar(espiritu); });
        System.out.println("Excepción capturada: " + ex.getMessage());
    }

    @Test
    void actualizarEspirituQueSeCreoYSeElimino() {
        espiritu=dao.crear(espiritu);
        dao.eliminar(espiritu.getId());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            dao.actualizar(espiritu); });
        System.out.println("Excepción capturada: " + ex.getMessage());
    }

    @Test
    void crearEspirituYAExistenteEnDB() {
        dao.crear(espiritu);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            dao.crear(espiritu); });
        System.out.println("Excepción capturada: " + ex.getMessage());
        dao.eliminar(espiritu.getId());
    }

    @Test
    void eliminarEspirituInexistente() {
        dao.crear(espiritu);
        dao.eliminar(espiritu.getId());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            dao.eliminar(espiritu.getId()); });
        System.out.println("Excepción capturada: " + ex.getMessage());

    }

    @Test
    void recuperarEspirituInexistente() {
        dao.crear(espiritu);
        dao.eliminar(espiritu.getId());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            dao.recuperar(espiritu.getId()); });
        System.out.println("Excepción capturada: " + ex.getMessage());

    }

    @Test
    void testRecuperarTodosNODevuelveTodosLosEspiritusOrdenados() {
        dao.crear(espiritu);
        dao.crear(espiritu2);
        dao.crear(espiritu3);
        List<Espiritu> espiritus = dao.recuperarTodos();

        assertNotEquals("Flora", espiritus.get(0).getNombre());

        dao.eliminar(espiritu.getId());
        dao.eliminar(espiritu2.getId());
        dao.eliminar(espiritu3.getId());
    }


}



