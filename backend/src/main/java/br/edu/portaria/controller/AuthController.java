package br.edu.portaria.controller;

import br.edu.portaria.dto.AuthDto.*;
import br.edu.portaria.security.JwtService;
import br.edu.portaria.service.AuthService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    Token entrar(@RequestBody Login dados) {
        return auth.entrar(dados);
    }

    @GetMapping("/sessao")
    Sessao sessao(@AuthenticationPrincipal Jwt jwt) {
        return auth.sessao(JwtService.usuarioId(jwt));
    }
}