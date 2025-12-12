package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.EspirituRepository;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.MediumRespository;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EspirituServiceImpl implements EspirituService {
    private final EspirituRepository espirituRepository;
    private final MediumRespository mediumRespository;

    public EspirituServiceImpl(EspirituRepository espirituRepository, MediumRespository mediumRespository){
        this.espirituRepository = espirituRepository;
        this.mediumRespository = mediumRespository;
    }

    @Override
    public Espiritu crear(Espiritu espiritu) { return espirituRepository.crear(espiritu);}

    @Override
    public Espiritu recuperar(Long espirituId) { return espirituRepository.recuperar(espirituId);}

    @Override
    public List<Espiritu> recuperarTodos() { return espirituRepository.recuperarTodos();}
    @Override
    public void actualizar(Espiritu espiritu) { espirituRepository.actualizar(espiritu);}

    @Override
    public void eliminar(Long espirituId) { espirituRepository.eliminar(espirituId);}

    @Override
    public Medium conectar(Long espirituId, Long mediumId){

        Medium mediumRecuperado = mediumRespository.recuperar(mediumId);
        Espiritu espirituAumentado = espirituRepository.recuperar(espirituId);

        espirituAumentado.realizarConexion(mediumRecuperado, espirituAumentado);

        espirituRepository.actualizar(espirituAumentado);
        mediumRespository.actualizar(mediumRecuperado);
        return mediumRecuperado;
    }

    @Override
    public List<Espiritu> espiritusDemoniacos(Sort.Direction d, Integer p, Integer c) {
        return espirituRepository.espiritusDemoniacos(d,p,c);
    }

    @Override
    public void dominar(Long espirituDominanteId, Long espirituADominarId) {
        espirituRepository.dominar(espirituDominanteId,espirituADominarId);
    }

}
