package ar.edu.unq.epersgeist.persistencia.dao.elastic;

import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EventoLog;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class SpectralListenerJob {

    private final EventoLogDAO eventoLogDAO;
    private final Random random = new Random();

    private final String[] mediums = {"Nacho", "Alan", "Martin", "Ivan", "Gabriel", "Tobi", "Emi", "Lu", "Valen", "Guido", "Ale", "Fabi"};
    private final String[] tipos = {"INVOCACION", "EXORCISMO"};

    private static final double UNQ_LAT = -34.706472;
    private static final double UNQ_LON = -58.278391;

    //1000 milisegundos (1 segundo)
//    @Scheduled(fixedRate = 200)
    public void generarEventoRandom() {

        String tipo = tipos[random.nextInt(tipos.length)];
        String medium = mediums[random.nextInt(mediums.length)];
        String idMedium = "m_" + medium.hashCode();

        //Ubicación Random (Solo UNQ)
        //aprox 300 metros de dispersión total
        double lat = UNQ_LAT + (random.nextDouble() * 0.003) - 0.0015;
        double lon = UNQ_LON + (random.nextDouble() * 0.003) - 0.0015;
        String coordenada = lat + "," + lon;

        EventoLog log = new EventoLog(
                tipo,
                idMedium,
                medium,
                coordenada
        );
        log.setTimestamp(LocalDateTime.now());

        eventoLogDAO.save(log);

        //System.out.println("[EN VIVO] Nuevo evento generado: " + tipo + " por " + medium);
    }
}