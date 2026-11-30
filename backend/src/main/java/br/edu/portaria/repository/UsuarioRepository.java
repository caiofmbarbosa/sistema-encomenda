package br.edu.portaria.repository;

import br.edu.portaria.entity.Usuario;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepository {
    private final JdbcClient db;

    public UsuarioRepository(JdbcClient db) {
        this.db = db;
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        return db.sql("select id, login, nome, senha, perfil from usuario where login = :login")
                .param("login", login).query(Usuario.class).optional();
    }
    public Optional<Usuario> buscarPorId(long id) {
        return db.sql("select id, login, nome, senha, perfil from usuario where id = :id")
                .param("id", id).query(Usuario.class).optional();
    }
}
