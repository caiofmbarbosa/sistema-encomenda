package br.edu.portaria.service;

import br.edu.portaria.dto.AuthDto.*;
import br.edu.portaria.entity.Usuario;
import br.edu.portaria.repository.UsuarioRepository;
import br.edu.portaria.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final AuthenticationManager authentication;
    private final UsuarioRepository usuarios;
    private final JwtService jwt;

    public AuthService(AuthenticationManager authentication, UsuarioRepository usuarios, JwtService jwt) {
        this.authentication = authentication;
        this.usuarios = usuarios;
        this.jwt = jwt;
    }

    public Token entrar(Login dados) {
        var tentativa = UsernamePasswordAuthenticationToken.unauthenticated(dados.username(), dados.password());
        try {
            var autenticado = authentication.authenticate(tentativa);
            var usuario = usuarios.buscarPorLogin(autenticado.getName()).orElseThrow(AuthService::credenciaisInvalidas);
            return new Token(jwt.emitir(usuario), sessao(usuario));
        } catch (AuthenticationException error) {
            throw credenciaisInvalidas();
        }
    }

    public Sessao sessao(long id) {
        return usuarios.buscarPorId(id).map(this::sessao).orElseThrow(AuthService::credenciaisInvalidas);
    }

    private Sessao sessao(Usuario usuario) {
        return new Sessao(usuario.id(), usuario.nome(), usuario.perfil());
    }

    private static ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
    }
}