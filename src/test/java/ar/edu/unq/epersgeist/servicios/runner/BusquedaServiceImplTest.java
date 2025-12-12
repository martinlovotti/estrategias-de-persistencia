package ar.edu.unq.epersgeist.servicios.runner;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;
import ar.edu.unq.epersgeist.servicios.BusquedaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class BusquedaServiceImplTest {
    @Autowired
    private BusquedaService service;

    private EspirituES e;
    private EspirituES e2;
    private EspirituES e3;
    private UbicacionES u;
    private UbicacionES u2;
    private UbicacionES u3;
    @BeforeEach
    void prepare() {
        e = new EspirituES("e1", "Ignis", "DEMONIACO",
                "Entidad de magma puro. Su presencia eleva la temperatura drásticamente. Odia el frío y el agua. Quema todo lo que toca.",
                "-34.7065,-58.2780");

        e2 = new EspirituES("e2", "Morten", "DEMONIACO",
                "Espíritu del ruido",
                "-34.7070,-58.2790"); // Biblioteca
        e3 =   new EspirituES("e3", "Tobro", "DEMONIACO", // Match con Tobi
                        "Un duque infernal que provoca ceguera espiritual y roba la energía vital de los docentes cansados.",
                        "-34.7065,-58.2780");

        u= new UbicacionES("u1", "Aula 60", "CEMENTERIO", 5000,
                "El epicentro de la maldición. Un aula abandonada donde el tiempo no pasa. Se escuchan lamentos y las paredes sangran tinta. Mucho frío.",
                "-34.7065,-58.2780");

        u2 = new UbicacionES("u2", "Sótano de Ingeniería", "CEMENTERIO", 4000,
                        "Un laberinto de tuberías oxidadas y oscuridad total. Hay ruidos mecánicos que parecen voces humanas. La presión del aire es insoportable.",
                        "-34.7075,-58.2765");

        u3 = new UbicacionES("u10", "Ágora", "SANTUARIO", 3000,
                "El punto de reunión central. La energía colectiva de los estudiantes crea una barrera de protección contra la soledad.",
                "-34.7063,-58.2775");

    }

    @AfterEach
    void borrarTodo(){
        service.deleteAll();
    }

    @Test
    void guardarEnES(){
        EspirituES espiritu = service.crear(e);
        assertNotNull(espiritu.getId());
    }

    @Test
    void recuperarConES(){
        EspirituES espiritu = service.crear(e);
        EspirituES recuperado = service.recuperar(espiritu.getId());
        assertEquals( "-34.7065,-58.2780",recuperado.getCoordenada());
    }

    @Test
    void eliminarConEs(){
        EspirituES espiritu = service.crear(e);
        service.eliminar(espiritu.getId());
        assertEquals(0, service.recuperarTodos().size());
    }

    @Test
    void buscarEspirituSimpatiaDevuelveListaConCoincidencias() {
        // Crear espíritus en el índice
        service.crear(e);
        service.crear(e2);
        service.crear(e3);

        // Ejecutar la query con un nombre parecido
        List<EspirituES> encontrados = service.buscarEspirituSimpatia("Tobi");

        // Verificar que el tamaño sea el esperado
        assertEquals(1, encontrados.size());
    }

    @Test
    void buscarEspirituFuzzyDevuelveListaConCoincidencias() {
        // Crear espíritus en el índice
        service.crear(e);
        service.crear(e2);
        service.crear(e3);

        // Ejecutar la query con un texto parecido a la descripción
        List<EspirituES> encontrados = service.buscarEspirituFuzzy("magmaAa");

        // Verificar que el tamaño sea el esperado
        assertEquals(1, encontrados.size());
    }

    @Test
    void buscarEspirituExactoDevuelveListaConCoincidencia() {
        // Crear espíritus en el índice
        service.crear(e);
        service.crear(e2);
        service.crear(e3);

        // Ejecutar la query con la descripción exacta de Ignis
        String descripcionExacta = "Espíritu del ruido";
        List<EspirituES> encontrados = service.buscarEspirituExacto(descripcionExacta);

        // Verificar que el tamaño sea el esperado
        assertEquals(1, encontrados.size());
    }

    @Test
    void buscarEspirituEstrictoDevuelveCoincidencia() {
        service.crear(e);
        service.crear(e2);
        service.crear(e3);

        List<EspirituES> encontrados = service.buscarEspirituEstricto("magma", "frío");
        assertEquals(1, encontrados.size()); // Solo Ignis cumple ambas condiciones
    }

    @Test
    void buscarEspirituFlexibleDevuelveCoincidencias() {
        service.crear(e);
        service.crear(e2);
        service.crear(e3);

        List<EspirituES> encontrados = service.buscarEspirituFlexible("ruido", "magma");
        assertEquals(2, encontrados.size()); // Morten y Ignis cumplen al menos una
    }

    @Test
    void buscarEspirituFraseDevuelveCoincidenciaExacta() {
        service.crear(e2); // "Espíritu del ruido"

        List<EspirituES> encontrados = service.buscarEspirituFrase("Espíritu del ruido");
        assertEquals(1, encontrados.size()); // Solo Morten
    }

    /**@Test
    void buscarEspirituSemanticoDevuelveCoincidencia() {
        service.crear(e);

        List<EspirituES> encontrados = service.buscarEspirituSemantico("lava");
        assertEquals(1, encontrados.size()); // Ignis por semántica
    }*/

    @Test
    void buscarEspirituHibridoDevuelveCoincidencia() {
        service.crear(e);

        List<EspirituES> encontrados = service.buscarEspirituHibrido("magma");
        assertEquals(1, encontrados.size()); // Ignis
    }

    @Test
    void buscarEspirituHibridoPorTipoDevuelveCoincidencia() {
        service.crear(e2);

        List<EspirituES> encontrados = service.buscarEspirituHibridoPorTipo("DEMONIACO", "ruido");
        assertEquals(1, encontrados.size()); // Morten
    }

    @Test
    void buscarEspiritusSimilaresDevuelveCoincidencias() {
        EspirituES esp = new EspirituES("e1", "Ignis", "DEMONIACO", "Espíritu de fuego y magma", "-34.7065,-58.2780");
        EspirituES esp2 = new EspirituES("e2", "Morten", "DEMONIACO", "Espíritu de fuego y ruido", "-34.7065,-58.2781");

        service.crear(esp);
        service.crear(esp2);

        List<EspirituES> encontrados = service.buscarEspiritusSimilares(e.getId());
        assertEquals(1, encontrados.size()); // Morten similar a Ignis por descripción/nombre
    }
//----------------------------------UBICACIONES
    // --- CRUD ---
    @Test
    void crearUbicacion() {
        UbicacionES creada = service.crearU(u);
        assertNotNull(creada.getId());
    }

    @Test
    void recuperarUbicacion() {
        service.crearU(u);
        UbicacionES recuperada = service.recuperarU(u.getId());
        assertEquals("Aula 60", recuperada.getNombre());
    }

    @Test
    void actualizarUbicacion() {
        service.crearU(u);
        u.setNombre("Aula 61");
        UbicacionES actualizada = service.actualizarU(u);
        assertEquals("Aula 61", actualizada.getNombre());
    }

    @Test
    void eliminarUbicacion() {
        service.crearU(u);
        service.eliminarU(u.getId());
        assertEquals(0, service.recuperarTodas().size());
    }

    @Test
    void recuperarTodasUbicaciones() {
        service.crearU(u);
        service.crearU(u2);
        service.crearU(u3);
        assertEquals(3, service.recuperarTodas().size());
    }

    // --- BÚSQUEDAS LÉXICAS ---
    @Test
    void buscarUbicacionFuzzy() {
        service.crearU(u);
        List<UbicacionES> encontrados = service.buscarUbicacionFuzzy("maldicion");
        assertEquals(1, encontrados.size());
    }

    @Test
    void buscarUbicacionExacta() {
        service.crearU(u2);
        List<UbicacionES> encontrados = service.buscarUbicacionExacta("Un laberinto de tuberías oxidadas y oscuridad total. Hay ruidos mecánicos que parecen voces humanas. La presión del aire es insoportable.");
        assertEquals(1, encontrados.size());
    }

    @Test
    void buscarUbicacionFrase() {
        service.crearU(u3);
        List<UbicacionES> encontrados = service.buscarUbicacionFrase("energía colectiva de los estudiantes");
        assertEquals(1, encontrados.size());
    }

    @Test
    void buscarUbicacionEstricta() {
        service.crearU(u);
        List<UbicacionES> encontrados = service.buscarUbicacionEstricta("maldición", "frío");
        assertEquals(1, encontrados.size());
    }

    @Test
    void buscarUbicacionFlexible() {
        service.crearU(u);
        service.crearU(u2);
        List<UbicacionES> encontrados = service.buscarUbicacionFlexible("maldición", "tuberías");
        assertEquals(2, encontrados.size());
    }

    // --- SEMÁNTICA / HÍBRIDA ---
    /**@Test
    void buscarUbicacionSemantico() {
        service.crearU(u);
        List<UbicacionES> encontrados = service.buscarUbicacionSemantico("aula");
        assertEquals(1, encontrados.size());
    }*/

    @Test
    void buscarUbicacionHibrido() {
        service.crearU(u2);
        List<UbicacionES> encontrados = service.buscarUbicacionHibrido("oscuridad");
        assertEquals(1, encontrados.size());
    }

    /**@Test
    void buscarUbicacionHibridoPorTipo() {
        service.crearU(u3);
        List<UbicacionES> encontrados = service.buscarUbicacionHibridoPorTipo("SANTUARIO", "energía");
        assertEquals(1, encontrados.size());
    }*/

    // --- SIMILARES ---
    @Test
    void buscarUbicacionesSimilares() {
        u = new UbicacionES("u1", "Aula 60", "CEMENTERIO", 5000,
                "Espacio oscuro con ruidos extraños y frío intenso", "-34.7065,-58.2780");

        u2 = new UbicacionES("u2", "Sótano de Ingeniería", "CEMENTERIO", 4000,
                "Oscuro sótano con ruidos mecánicos y presión insoportable", "-34.7075,-58.2765");

        service.crearU(u);
        service.crearU(u2);

        List<UbicacionES> encontrados = service.buscarUbicacionesSimilares(u.getId());
        assertEquals(1, encontrados.size()); // u2 similar a u por compartir "ruidos"/"oscuridad"
    }







}