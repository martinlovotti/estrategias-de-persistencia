package ar.edu.unq.epersgeist.servicios.impl;

import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.ReporteSantuarioMasCorrupto;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.persistencia.dao.repositorys.UbicacionRepository;
import ar.edu.unq.epersgeist.servicios.EstadisticaService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class EstadisticaServiceImpl implements EstadisticaService {
    private final UbicacionRepository ubicacionRepository;

    public EstadisticaServiceImpl(UbicacionRepository ubicacionRepository) {
        this.ubicacionRepository = ubicacionRepository;
    }

    public ReporteSantuarioMasCorrupto santuarioCorrupto() {
        Ubicacion santuarioMasCorrupto= ubicacionRepository.santuarioMasCorrupto();
        Medium mediumMasCorrupto= ubicacionRepository.mediumConMasDemoniosEn(santuarioMasCorrupto.getId());
        Integer cantDemoniosEnSantuario = ubicacionRepository.cantDemoniosEn(santuarioMasCorrupto.getId());
        Integer cantDemoniosLibresEnSantuario = ubicacionRepository.cantDemoniosLibresEn(santuarioMasCorrupto.getId());

        return new ReporteSantuarioMasCorrupto(
                        santuarioMasCorrupto.getNombre(),
                        mediumMasCorrupto,
                        cantDemoniosEnSantuario,
                        cantDemoniosLibresEnSantuario);
    }

}
