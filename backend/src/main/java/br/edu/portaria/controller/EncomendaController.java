package br.edu.portaria.controller;

import br.edu.portaria.dto.EncomendaDto.*;
import br.edu.portaria.entity.Destinatario;
import br.edu.portaria.entity.Encomenda;
import br.edu.portaria.security.JwtService;
import br.edu.portaria.service.EncomendaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class EncomendaController {
    private final EncomendaService encomendas;

    public EncomendaController(EncomendaService encomendas) {
        this.encomendas = encomendas;
    }

    @GetMapping("/encomendas")
    List<Encomenda> listar(@AuthenticationPrincipal Jwt jwt) {
        return encomendas.listar(filtroMorador(jwt));
    }

    @GetMapping("/encomendas/{id}")
    Detalhe detalhe(@PathVariable long id, @AuthenticationPrincipal Jwt jwt) {
        return encomendas.detalhe(id, filtroMorador(jwt));
    }

    @GetMapping("/operacao/destinatarios")
    List<Destinatario> destinatarios() {
        return encomendas.destinatarios();
    }

    @PostMapping("/operacao/encomendas")
    @ResponseStatus(HttpStatus.CREATED)
    Criada registrar(@RequestBody Registro dados, @AuthenticationPrincipal Jwt jwt) {
        return encomendas.registrar(dados, JwtService.usuarioId(jwt));
    }

    @PostMapping("/operacao/encomendas/{id}/encerramento")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void encerrar(@PathVariable long id, @RequestBody Encerramento dados, @AuthenticationPrincipal Jwt jwt) {
        encomendas.encerrar(id, dados, JwtService.usuarioId(jwt));
    }

    private Long filtroMorador(Jwt jwt) {
        return JwtService.morador(jwt) ? JwtService.usuarioId(jwt) : null;
    }
}