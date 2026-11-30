package br.edu.portaria.repository;

import br.edu.portaria.entity.Evento;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EventoRepository {
    private final JdbcClient db;

    public EventoRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Evento> listar(long encomenda) {
        return db.sql("""
            select e.momento, e.tipo, u.nome as autor, e.responsavel, e.observacao
            from evento e join usuario u on u.id=e.autor_id
            where e.encomenda_id=:encomenda order by e.id
            """).param("encomenda", encomenda).query(Evento.class).list();
    }

    public void inserir(long encomenda, long autor, OffsetDateTime momento, String tipo,
                        String responsavel, String observacao) {
        db.sql("""
            insert into evento(encomenda_id,autor_id,momento,tipo,responsavel,observacao)
            values (:encomenda,:autor,:momento,:tipo,:responsavel,:observacao)
            """).param("encomenda", encomenda).param("autor", autor).param("momento", momento)
                .param("tipo", tipo).param("responsavel", responsavel, Types.VARCHAR)
                .param("observacao", observacao, Types.VARCHAR).update();
    }
}