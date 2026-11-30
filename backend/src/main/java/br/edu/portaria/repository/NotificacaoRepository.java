package br.edu.portaria.repository;

import br.edu.portaria.entity.Notificacao;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class NotificacaoRepository {
    private final JdbcClient db;

    public NotificacaoRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Notificacao> listar(long morador) {
        return db.sql("""
            select id,encomenda_id,momento,mensagem,lida
            from notificacao where morador_id=:morador order by id desc
            """).param("morador", morador).query(Notificacao.class).list();
    }

    public void ler(long morador, List<Long> ids) {
        if (ids.isEmpty()) return;
        db.sql("update notificacao set lida=true where morador_id=:morador and id in (:ids)")
                .param("morador", morador).param("ids", ids).update();
    }

    public void inserir(long encomenda, OffsetDateTime momento, String mensagem) {
        db.sql("""
            insert into notificacao(encomenda_id,morador_id,momento,mensagem)
            select id,morador_id,:momento,:mensagem from encomenda where id=:encomenda
            """).param("momento", momento).param("mensagem", mensagem).param("encomenda", encomenda).update();
    }
}