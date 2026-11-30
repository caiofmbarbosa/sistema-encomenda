package br.edu.portaria.repository;

import br.edu.portaria.entity.Destinatario;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class DestinatarioRepository {
    private static final String VINCULOS = """
        from vinculo v join unidade u on u.id=v.unidade_id join usuario m on m.id=v.usuario_id
        where u.ativa and m.perfil='MORADOR'
        """;
    private final JdbcClient db;

    public DestinatarioRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Destinatario> listar() {
        return db.sql("select u.id as unidade_id, u.codigo as unidade, m.id as morador_id, m.nome as morador "
                + VINCULOS + " order by u.codigo, m.nome").query(Destinatario.class).list();
    }

    public boolean valido(long unidade, long morador) {
        return db.sql("select exists(select 1 " + VINCULOS + " and u.id=:unidade and m.id=:morador)")
                .param("unidade", unidade).param("morador", morador).query(Boolean.class).single();
    }
}