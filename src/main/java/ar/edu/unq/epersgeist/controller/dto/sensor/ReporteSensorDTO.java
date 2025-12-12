package ar.edu.unq.epersgeist.controller.dto.sensor;

import ar.edu.unq.epersgeist.modelo.ReporteSensor;

public record ReporteSensorDTO(String tipo,
                               String unidad,
                               Double promedio,
                               Double minimo,
                               Double maximo,
                               Long cantidad) {

    public static ReporteSensorDTO desdeModelo(ReporteSensor reporte){
        return new ReporteSensorDTO(
                reporte.getTipo(),
                reporte.getUnidad(),
                reporte.getPromedio(),
                reporte.getMinimo(),
                reporte.getMaximo(),
                reporte.getCantidadDeReportes());
    }
}
