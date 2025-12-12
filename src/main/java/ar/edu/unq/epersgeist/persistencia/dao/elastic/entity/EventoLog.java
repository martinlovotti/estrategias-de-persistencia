package ar.edu.unq.epersgeist.persistencia.dao.elastic.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Document(indexName = "epergeist-logs")
public class EventoLog {

    @Id
    private String id;

    @Field(type = FieldType.Keyword)
    private String tipoEvento; // "INVOCACION", "EXORCISMO"

    @Field(type = FieldType.Keyword)
    private String mediumId;

    @Field(type = FieldType.Keyword)
    private String nombreMedium;

    @GeoPointField
    private String coordenada; //lat,lon

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second_millis)
    private LocalDateTime timestamp;

    public EventoLog(String tipoEvento, String mediumId, String nombreMedium, String coordenada) {
        this.tipoEvento = tipoEvento;
        this.mediumId = mediumId;
        this.nombreMedium = nombreMedium;
        this.coordenada = coordenada;
        this.timestamp = LocalDateTime.now();
    }
}