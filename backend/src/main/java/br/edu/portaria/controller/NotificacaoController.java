package br.edu.portaria.controller;

import br.edu.portaria.entity.Notificacao;
import br.edu.portaria.security.JwtService;
import br.edu.portaria.service.NotificacaoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {
    private final NotificacaoService notificacoes;

    public NotificacaoController(NotificacaoService notificacoes) {
        this.notificacoes = notificacoes;
    }

    @GetMapping
    List<Notificacao> listar(@AuthenticationPrincipal Jwt jwt) {
        return notificacoes.listar(JwtService.usuarioId(jwt));
    }

    @PostMapping("/leitura")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void ler(@RequestBody List<Long> ids, @AuthenticationPrincipal Jwt jwt) {
        notificacoes.marcarComoLidas(JwtService.usuarioId(jwt), ids);
    }
}