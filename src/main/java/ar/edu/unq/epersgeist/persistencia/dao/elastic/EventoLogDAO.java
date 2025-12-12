package ar.edu.unq.epersgeist.persistencia.dao.elastic;

import ar.edu.unq.epersgeist.persistencia.dao.elastic.entity.EventoLog;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface EventoLogDAO extends ElasticsearchRepository<EventoLog, String> {
}
