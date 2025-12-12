package ar.edu.unq.epersgeist.modelo;

import lombok.*;

@Getter @Setter @NoArgsConstructor @ToString

public class ReporteSantuarioMasCorrupto {
    private String nombreSantuario;
    private Medium mediumMasCorrupto;
    private int cantidadDemoniosTotales;
    private int cantidadDemoniosLibres;

    public ReporteSantuarioMasCorrupto(String nombreSantuario,
                                       Medium mediumMasCorrupto,
                                       int cantidadDemoniosTotales,
                                       int cantidadDemoniosLibres) {
        this.nombreSantuario = nombreSantuario;
        this.mediumMasCorrupto = mediumMasCorrupto;
        this.cantidadDemoniosTotales = cantidadDemoniosTotales;
        this.cantidadDemoniosLibres = cantidadDemoniosLibres;
    }
}
