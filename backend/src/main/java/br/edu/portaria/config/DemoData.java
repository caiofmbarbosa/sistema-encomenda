package br.edu.portaria.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class DemoData implements ApplicationRunner {
    private final JdbcTemplate db;
    private final PasswordEncoder encoder;
    private final String password;

    public DemoData(JdbcTemplate db, PasswordEncoder encoder, @Value("${PORTARIA_DEMO_PASSWORD}") String password) {
        this.db = db;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (Boolean.TRUE.equals(db.queryForObject("select exists(select 1 from usuario)", Boolean.class))) return;

        db.update("""
            insert into unidade(codigo,ativa) values ('A-104',true),('B-203',true),('C-301',false)
            on conflict(codigo) do nothing
            """);
        String hash = encoder.encode(password);
        db.update("""
            insert into usuario(login,nome,senha,perfil) values
                ('portaria','João Silva',?,'PORTARIA'), ('morador','Maria Silva',?,'MORADOR'),
                ('admin','Ana Costa',?,'ADMIN'), ('paulo','Paulo Lima',?,'MORADOR')
            on conflict(login) do nothing
            """, hash, hash, hash, hash);
        db.update("""
            insert into vinculo(usuario_id,unidade_id)
            select u.id,n.id from usuario u cross join unidade n
            where (u.login='morador' and n.codigo='B-203')
               or (u.login='paulo' and n.codigo in ('A-104','C-301'))
            on conflict do nothing
            """);
    }
}