package br.edu.portaria.security;

import br.edu.portaria.entity.Usuario;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String emitir(Usuario usuario) {
        Instant agora = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER)
                .subject(Long.toString(usuario.id())).issuedAt(agora).expiresAt(agora.plus(30, ChronoUnit.MINUTES))
                .claim("perfil", usuario.perfil().name()).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    public static long usuarioId(Jwt token) {
        return Long.parseLong(token.getSubject());
    }

    public static boolean morador(Jwt token) {
        return Usuario.Perfil.MORADOR.name().equals(token.getClaimAsString("perfil"));
    }
}