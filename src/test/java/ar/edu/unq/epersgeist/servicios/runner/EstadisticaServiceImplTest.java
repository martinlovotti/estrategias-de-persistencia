package ar.edu.unq.epersgeist.servicios.runner;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.servicios.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class EstadisticaServiceImplTest {
    @Autowired
    private EstadisticaService estadisticaService;
    @Autowired
    private MediumService mService;
    @Autowired
    private EspirituService eService;
    @Autowired
    private UbicacionService uService;
    @Autowired
    private TestService tService;

    private Medium medium1;
    private Medium medium2;
    private Medium medium3;
    private Espiritu demonio1;
    private Espiritu demonio2;
    private Espiritu demonio3;
    private Espiritu angel1;
    private Espiritu demonioLibre1;
    private Espiritu demonioLibre2;
    private Ubicacion santuario1;
    private Ubicacion santuario2;
    private Ubicacion cementerio1;

    @BeforeEach
    void prepare() {
        santuario1= new Ubicacion("Basilica de San Pedro", 100, tipoUbicacion.SANTUARIO);
        santuario2= new Ubicacion("Sagrada Familia", 50, tipoUbicacion.SANTUARIO);
        cementerio1= new Ubicacion("Cementerio de La Recoleta", 10, tipoUbicacion.CEMENTERIO);
        uService.crear(santuario1);
        uService.crear(santuario2);
        uService.crear(cementerio1);

        medium1 = new Medium("Angus", 500, 50, santuario1);
        medium2 = new Medium("Malcolm", 500, 5, santuario1);
        medium3 = new Medium("Bon", 500, 5, santuario1);
        mService.crear(medium1);
        mService.crear(medium2);
        mService.crear(medium3);

        demonio1 = new Espiritu(santuario1, tipoEspiritu.DEMONIACO, 20, "Demonio1");
        demonio2 = new Espiritu(santuario1, tipoEspiritu.DEMONIACO, 5, "Demonio2");
        demonio3 = new Espiritu(santuario1, tipoEspiritu.DEMONIACO, 20, "Demonio3");
        angel1 = new Espiritu(santuario1, tipoEspiritu.ANGELICAL, 5, "Angel1");
        demonioLibre1 = new Espiritu(santuario1, tipoEspiritu.DEMONIACO, 5, "DemonioLibre");
        demonioLibre2 = new Espiritu(santuario2, tipoEspiritu.DEMONIACO, 5, "DemonioLibre");
        demonio1.setMedium(medium1);
        demonio2.setMedium(medium1);
        demonio3.setMedium(medium2);
        angel1.setMedium(medium1);

        eService.crear(demonio1);
        eService.crear(demonio2);
        eService.crear(demonio3);
        eService.crear(angel1);
        eService.crear(demonioLibre1);
        eService.crear(demonioLibre2);
    }

    @Test
    void testReporteSantuarioMasCorrupto() {
        var reporte = estadisticaService.santuarioCorrupto();

        assertEquals("Basilica de San Pedro", reporte.getNombreSantuario());
        assertEquals("Angus", reporte.getMediumMasCorrupto().getNombre());
        assertEquals(4, reporte.getCantidadDemoniosTotales());
        assertEquals(1, reporte.getCantidadDemoniosLibres());
    }

    @AfterEach
    void cleanup() {
        tService.limpiarBaseDeDatos();
    }
}