package ar.edu.unq.epersgeist.persistencia.dao.elastic;

import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EspirituES;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EventoLog;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.UbicacionES;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RequiredArgsConstructor
@Component
public class DataSeeder implements CommandLineRunner {

    private final EventoLogDAO eventoLogDAO;
    private final EspirituESDAO espirituRepo;
    private final UbicacionESDAO ubicacionRepo;

    private final Random random = new Random();

    private final String[] mediumsNombres = {"Tobi", "Emi", "Lu", "Valen", "Guido", "Ale", "Fabi"};
    private final String[] tiposEventos = {"INVOCACION", "EXORCISMO"};

    @Override
    public void run(String... args) {
        System.out.println("🌱 --- INICIANDO SEMBRADO DE CATALOGO (UNQ) ---");

        eventoLogDAO.deleteAll();
        espirituRepo.deleteAll();
        ubicacionRepo.deleteAll();

        cargarEspiritus();
        cargarUbicaciones();
        cargarLogsSimulados();

        System.out.println("🌳 --- DATOS CARGADOS: Logs y Catalogo listos ---");
    }

    private void cargarLogsSimulados() {
        List<EventoLog> logs = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            String tipo = tiposEventos[random.nextInt(tiposEventos.length)];
            int mediumIndex = random.nextInt(mediumsNombres.length);
            String nombreMedium = mediumsNombres[mediumIndex];
            String idMedium = "m_" + (mediumIndex + 1); // Generamos un ID ficticio consistente

            //Generar Coordenada cerca de la UNQ
            //Variación de aprox 1.5km a la redonda
            double lat = -34.7065 + (random.nextDouble() * 0.03) - 0.015;
            double lon = -58.2780 + (random.nextDouble() * 0.03) - 0.015;
            String coordenada = lat + "," + lon;

            EventoLog log = new EventoLog(
                    tipo,
                    idMedium,
                    nombreMedium,
                    coordenada
            );

            //Timestamp aleatorio en las últimas 48hs
            log.setTimestamp(LocalDateTime.now().minusHours(random.nextInt(48)));

            logs.add(log);
        }

        eventoLogDAO.saveAll(logs);
        System.out.println("100 Logs de Invocacion/Exorcismo generados.");
    }

    private void cargarEspiritus() {
        List<EspirituES> lista = List.of(

                new EspirituES("e1", "Ignis", "DEMONIACO",
                        "Una entidad ancestral nacida de la roca fundida. Su piel es corteza volcánica y su sangre es lava. Eleva la temperatura del ambiente hasta derretir el metal. Representa la destrucción por calor extremo.",
                        "-34.7065,-58.2780"),

                new EspirituES("e2", "Morten", "DEMONIACO",
                        "Espíritu del ruido y la confusión. Genera gritos ensordecedores y susurros que llevan a la locura. Se alimenta del estrés de los estudiantes.",
                        "-34.7070,-58.2790"),

                new EspirituES("e3", "Tobro", "DEMONIACO",
                        "Un duque infernal que provoca ceguera espiritual y roba la energía vital de los docentes cansados.",
                        "-34.7065,-58.2780"),

                new EspirituES("e4", "Emim", "DEMONIACO",
                        "El terror de los antiguos. Una entidad gigante que aplasta la voluntad y genera una presión insoportable en el pecho.",
                        "-34.7070,-58.2790"),

                new EspirituES("e5", "Guideon", "DEMONIACO",
                        "El guía de los perdidos. Lleva a los viajeros hacia abismos sin fondo prometiendo falsos atajos.",
                        "-34.7060,-58.2770"),

                new EspirituES("e6", "Fara", "DEMONIACO",
                        "El tejedor de mentiras. Un demonio sutil que reescribe la historia y confunde los recuerdos de sus víctimas.",
                        "-34.7100,-58.2600"),

                new EspirituES("e7", "Aler", "DEMONIACO",
                        "Un espíritu del viento corrupto que trae tormentas, susurros enloquecedores y mala suerte en los juegos de azar.",
                        "-34.7000,-58.2900"),

                new EspirituES("e8", "Valac", "DEMONIACO",
                        "El profanador de la inocencia. Monta un dragón bicéfalo y tiene el poder de encontrar tesoros ocultos y serpientes.",
                        "-34.7050,-58.2800"),

                new EspirituES("e9", "Luxi", "DEMONIACO",
                        "Sombra viviente que se arrastra por los rincones oscuros. Experto en sigilo y ataques por la espalda. Teme a la luz fuerte.",
                        "-34.7080,-58.2750"),

                new EspirituES("e10", "Necro", "DEMONIACO",
                        "Un ente de descomposición y enfermedad. Donde pisa, las plantas mueren y el aire huele a podrido.",
                        "-34.7050,-58.2800"),

                new EspirituES("e11", "Balam", "DEMONIACO",
                        "Un rey terrible con tres cabezas. Habla con voz ronca y conoce el pasado, presente y futuro. Otorga ingenio y astucia.",
                        "-34.7090,-58.2810"),

                new EspirituES("e12", "Marthin", "DEMONIACO",
                        "El ladrón de identidad. Un espíritu que roba rostros y voces, sembrando la desconfianza entre amigos.",
                        "-34.7020,-58.2850"),

                new EspirituES("e13", "Ivar", "DEMONIACO",
                        "El deshuesador. Un guerrero esquelético que disfruta del combate físico y el dolor ajeno.",
                        "-34.7060,-58.2780"),

                new EspirituES("e14", "Gabrion", "DEMONIACO",
                        "La burla celestial. Una parodia grotesca de un ángel que corrompe los rezos y las plegarias.",
                        "-34.7070,-58.2790"),

                new EspirituES("e15", "Gabriel", "ANGELICAL",
                        "Mensajero de luz blanca. Transmite paz absoluta y claridad mental. Su espada de energía purifica el ambiente.",
                        "-34.7000,-58.2900"),

                new EspirituES("e16", "Aqua", "ANGELICAL",
                        "Espíritu elemental de agua sanadora. Fluye como un río tranquilo y cura las heridas del alma. Apaga los incendios de la ira.",
                        "-34.7100,-58.2600"),

                new EspirituES("e17", "Lux", "ANGELICAL",
                        "Un guardián inamovible. Crea escudos de fuerza que protegen a los médiums débiles. Es lento pero indestructible.",
                        "-34.7063,-58.2785"),

                new EspirituES("e18", "Lumos", "ANGELICAL",
                        "Una pequeña esfera de luz brillante que guía a los perdidos en la oscuridad. Inofensivo pero muy veloz.",
                        "-34.7090,-58.2810"),

                new EspirituES("e19", "Emma", "ANGELICAL",
                        "El sanador de batalla. Un ángel guerrero que prefiere curar antes que luchar, pero no duda en defender el santuario.",
                        "-34.7020,-58.2850"),

                new EspirituES("e20", "Glitch", "DEMONIACO",
                        "Un ente digital nacido de código corrupto y servidores sobrecalentados. Se manifiesta mostrando su rostro en las pantallas, luces parpadeantes y un zumbido eléctrico constante. Provoca pérdida de memoria, bucles temporales y la sensación de que la realidad está 'colgada' o pixelada.",
                        "-34.7062,-58.2782"),

                new EspirituES("e21", "Efreet", "DEMONIACO",
                        "Un genio del desierto que controla las tormentas de arena y el calor seco del sol. No quema, pero deshidrata a sus víctimas.",
                        "-34.7060,-58.2770"),

                new EspirituES("e22", "Tesla", "DEMONIACO",
                        "Espíritu de la electricidad pura. Viaja a través de cables de alta tensión y genera chispas y cortocircuitos. Huele a ozono quemado.",
                        "-34.7055,-58.2790"),

                new EspirituES("e23", "Lamenta", "DEMONIACO",
                        "El espectro de una mujer que encontró su fin en el fondo del río. Su piel es pálida y azulada, su cabello flota como algas. Transmite la sensación de pulmones llenos de líquido y asfixia.",
                        "-34.7150,-58.2200"),

                new EspirituES("e24", "Nympha", "ANGELICAL",
                        "Espíritu protector de los lagos y fuentes. Su presencia purifica el agua estancada y trae vida a la flora acuática.",
                        "-34.7100,-58.2600")


        );
        espirituRepo.saveAll(lista);
        System.out.println("24 Espiritus cargados.");
    }

    private void cargarUbicaciones() {
        List<UbicacionES> lista = List.of(
                //CEMENTERIOS
                new UbicacionES("u1", "Aula 60", "CEMENTERIO", 5000,
                        "El epicentro de la maldición. Un aula abandonada donde el tiempo no pasa. Se escuchan lamentos y las paredes sangran tinta. Mucho frío y una atmósfera de lección eterna que nunca termina.",
                        "-34.7065,-58.2780"),

                new UbicacionES("u2", "Sótano de Ingeniería", "CEMENTERIO", 4000,
                        "Un laberinto con paredes de hormigón húmedo, tuberías oxidadas y oscuridad total. Hay ruidos mecánicos que parecen voces humanas. La presión del aire es insoportable.",
                        "-34.7075,-58.2765"),

                new UbicacionES("u3", "Cementerio de Ezpeleta", "CEMENTERIO", 8000,
                        "Tierra consagrada a la muerte. Niebla perpetua, lápidas rotas y una sensación de ser observado constantemente.",
                        "-34.7300,-58.2400"),

                new UbicacionES("u4", "Pasillo Infinito", "CEMENTERIO", 3000,
                        "Un corredor en el Pabellón Central que parece alargarse cuanto más caminas. Las luces parpadean y se ven sombras.",
                        "-34.7062,-58.2782"),

                new UbicacionES("u5", "Laboratorio Quemado", "CEMENTERIO", 4500,
                        "Antiguo laboratorio de química destruido por un incendio. Aún huele a azufre y ceniza. Ideal para espíritus de fuego.",
                        "-34.7055,-58.2790"),

                new UbicacionES("u6", "Iglesia Don Bosco", "SANTUARIO", 10000,
                        "Un templo masivo lleno de vitrales y luz divina. Los demonios no pueden entrar aquí sin quemarse. El aire huele a incienso.",
                        "-34.7000,-58.2900"),

                new UbicacionES("u7", "Biblioteca Silenciosa", "SANTUARIO", 2000,
                        "Un refugio de conocimiento y calma. El silencio es absoluto y protector. Ideal para meditación y estudio.",
                        "-34.7070,-58.2790"),

                new UbicacionES("u8", "Parque de la Cervecería", "SANTUARIO", 1500,
                        "Un espacio verde abierto lleno de árboles antiguos. La energía es vibrante y social, aunque caótica por la noche.",
                        "-34.7200,-58.2500"),

                new UbicacionES("u9", "Ribera de Quilmes", "SANTUARIO", 5000,
                        "La costa del río. Agua, viento y naturaleza salvaje. Un lugar de poder neutral conectado con las mareas.",
                        "-34.7150,-58.2200"),

                new UbicacionES("u10", "Ágora", "SANTUARIO", 3000,
                        "El punto de reunión central. La energía colectiva de los estudiantes crea una barrera de protección contra la soledad.",
                        "-34.7063,-58.2775"),

                new UbicacionES("u11", "Biblioteca Antigua", "SANTUARIO", 2000,
                        "Pasillos infinitos de estanterías con libros prohibidos. El silencio es absoluto y el olor a papel viejo inunda el aire.",
                        "-34.7070,-58.2790"),

                new UbicacionES("u12", "Túneles de Desagüe", "CEMENTERIO", 3000,
                        "Canales subterráneos donde fluye agua sucia. Hay ratas, basura acumulada y un olor nauseabundo a descomposición.",
                        "-34.7300,-58.2400")


        );
        ubicacionRepo.saveAll(lista);
        System.out.println("12 Ubicaciones cargadas.");
    }
}