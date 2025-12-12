package ar.edu.unq.epersgeist.servicios.runner;

import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.EspirituDAO;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.MediumDAO;
import ar.edu.unq.epersgeist.persistencia.dao.DAOs.sql.UbicacionDAO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.EspirituESDAO;
import ar.edu.unq.epersgeist.persistencia.dao.elastic.UbicacionESDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.EspirituMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.MediumMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.UbicacionMongoDAO;
import ar.edu.unq.epersgeist.persistencia.dao.neo.UbicacionNeo4JDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TestServiceImpl implements TestService {

    private final MediumDAO mediumDAO;
    private final UbicacionDAO ubicacionDAO;
    private final EspirituDAO espirituDAO;
    private final UbicacionNeo4JDAO ubicacionNeo4JDAO;
    private final EspirituMongoDAO espirituMongoDAO;
    private final MediumMongoDAO mediumMongoDAO;
    private final UbicacionMongoDAO ubicacionMongoDAO;
    private final EspirituESDAO espirituESDAO;
    private final UbicacionESDAO ubicacionESDAO;

    public TestServiceImpl(MediumDAO mediumDAO,
                       UbicacionDAO ubicacionDAO,
                       EspirituDAO espirituDAO,
                       UbicacionNeo4JDAO ubicacionNeo4JDAO,
                       EspirituMongoDAO espirituMongoDAO,
                       MediumMongoDAO mediumMongoDAO,
                       UbicacionMongoDAO ubicacionMongoDAO,
                           EspirituESDAO espirituESDAO,
                           UbicacionESDAO ubicacionESDAO) {
        this.mediumDAO = mediumDAO;
        this.ubicacionDAO = ubicacionDAO;
        this.espirituDAO = espirituDAO;
        this.ubicacionNeo4JDAO = ubicacionNeo4JDAO;
        this.espirituMongoDAO = espirituMongoDAO;
        this.mediumMongoDAO = mediumMongoDAO;
        this.ubicacionMongoDAO = ubicacionMongoDAO;
        this.espirituESDAO = espirituESDAO;
        this.ubicacionESDAO = ubicacionESDAO;
    }

    @Transactional
    public void limpiarBaseDeDatos() {
        espirituDAO.deleteAll();
        mediumDAO.deleteAll();
        ubicacionDAO.deleteAll();
        ubicacionNeo4JDAO.deleteAll();
        espirituMongoDAO.deleteAll();
        mediumMongoDAO.deleteAll();
        ubicacionMongoDAO.deleteAll();
        espirituESDAO.deleteAll();
        ubicacionESDAO.deleteAll();
    }
}
