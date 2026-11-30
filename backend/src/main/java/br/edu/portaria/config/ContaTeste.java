package br.edu.portaria.config;

import br.edu.portaria.entity.Usuario.Perfil;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("conta-teste")
public class ContaTeste implements ApplicationRunner {
    private final JdbcClient db;
    private final PasswordEncoder encoder;
    private final String senhaPorteiro;
    private final String senhaSindico;

    public ContaTeste(JdbcClient db, PasswordEncoder encoder,
                      @Value("${PORTARIA_TEST_PORTEIRO_PASSWORD}") String senhaPorteiro,
                      @Value("${PORTARIA_TEST_SINDICO_PASSWORD}") String senhaSindico) {
        this.db = db;
        this.encoder = encoder;
        this.senhaPorteiro = senhaPorteiro;
        this.senhaSindico = senhaSindico;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var morador = db.sql("select id from usuario where login='morador.teste' and perfil='MORADOR'")
                .query(Long.class).optional().orElseThrow(() -> new IllegalStateException("Morador de teste não encontrado."));

        cadastrar("porteiro.teste", "Porteiro de Teste", Perfil.PORTARIA, senhaPorteiro);
        cadastrar("sindico.teste", "Síndico de Teste", Perfil.ADMIN, senhaSindico);

        long unidade = db.sql("""
            insert into unidade (codigo, ativa) values ('TESTE-101', true)
            returning id
            """).query(Long.class).single();
        db.sql("insert into vinculo (usuario_id, unidade_id) values (:morador, :unidade)")
                .param("morador", morador).param("unidade", unidade).update();
    }

    private void cadastrar(String login, String nome, Perfil perfil, String senha) {
        if (senha.length() < 16 || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Use uma senha de teste com pelo menos 16 caracteres e até 72 bytes.");
        }
        db.sql("""
            insert into usuario (login, nome, senha, perfil)
            values (:login, :nome, :senha, :perfil)
            """).param("login", login).param("nome", nome)
                .param("senha", encoder.encode(senha)).param("perfil", perfil.name()).update();
    }
}
