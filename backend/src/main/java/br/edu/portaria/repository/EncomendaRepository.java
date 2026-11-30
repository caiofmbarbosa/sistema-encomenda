package br.edu.portaria.repository;

import br.edu.portaria.entity.Encomenda;
import br.edu.portaria.entity.Encomenda.Estado;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EncomendaRepository {
    private static final String CONSULTA = """
        select e.id, u.codigo as unidade, m.nome as morador, e.transportadora, e.rastreio,
               e.descricao, e.estado, e.recebido_em, e.encerrado_em, f.nome as recebido_por
        from encomenda e join unidade u on u.id=e.unidade_id
        join usuario m on m.id=e.morador_id join usuario f on f.id=e.recebido_por
        """;
    private final JdbcClient db;

    public EncomendaRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Encomenda> listar(Long morador) {
        if (morador == null) {
            return db.sql(CONSULTA + " order by e.id desc").query(Encomenda.class).list();
        }
        return db.sql(CONSULTA + " where e.morador_id=:morador order by e.id desc")
                .param("morador", morador).query(Encomenda.class).list();
    }

    public Optional<Encomenda> buscar(long id, Long morador) {
        String sql = CONSULTA + " where e.id=:id";
        var consulta = db.sql(morador == null ? sql : sql + " and e.morador_id=:morador").param("id", id);
        if (morador != null) consulta.param("morador", morador);
        return consulta.query(Encomenda.class).optional();
    }

    public long inserir(long unidade, long morador, long autor, OffsetDateTime agora,
                        String transportadora, String rastreio, String descricao) {
        return db.sql("""
            insert into encomenda(unidade_id,morador_id,recebido_por,recebido_em,transportadora,rastreio,descricao,estado)
            values (:unidade,:morador,:autor,:agora,:transportadora,:rastreio,:descricao,'AGUARDANDO_RETIRADA')
            returning id
            """).param("unidade", unidade).param("morador", morador).param("autor", autor)
                .param("agora", agora).param("transportadora", transportadora).param("rastreio", rastreio)
                .param("descricao", descricao).query(Long.class).single();
    }

    public boolean encerrar(long id, Estado estado, OffsetDateTime agora) {
        return db.sql("""
            update encomenda set estado=:estado, encerrado_em=:agora
            where id=:id and estado='AGUARDANDO_RETIRADA'
            """).param("estado", estado.name()).param("agora", agora).param("id", id).update() == 1;
    }
}