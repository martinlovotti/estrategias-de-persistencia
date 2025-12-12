package ar.edu.unq.epersgeist.modelo;

import lombok.*;

@Getter @Setter @NoArgsConstructor @ToString @AllArgsConstructor

public class ReporteSensor {
    private String tipo;
    private String unidad;
    private Double promedio;
    private Double minimo;
    private Double maximo;
    private Long cantidadDeReportes;

}
