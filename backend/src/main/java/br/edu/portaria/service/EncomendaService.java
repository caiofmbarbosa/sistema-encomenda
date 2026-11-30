package br.edu.portaria.service;

import br.edu.portaria.dto.EncomendaDto.*;
import br.edu.portaria.entity.Destinatario;
import br.edu.portaria.entity.Encomenda;
import br.edu.portaria.entity.Encomenda.Estado;
import br.edu.portaria.repository.*;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EncomendaService {
    private static final ZoneId FORTALEZA = ZoneId.of("America/Fortaleza");
    private final EncomendaRepository encomendas;
    private final DestinatarioRepository destinatarios;
    private final EventoRepository eventos;
    private final NotificacaoRepository notificacoes;

    public EncomendaService(EncomendaRepository encomendas, DestinatarioRepository destinatarios,
                            EventoRepository eventos, NotificacaoRepository notificacoes) {
        this.encomendas = encomendas;
        this.destinatarios = destinatarios;
        this.eventos = eventos;
        this.notificacoes = notificacoes;
    }

    public List<Encomenda> listar(Long morador) {
        return encomendas.listar(morador);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Detalhe detalhe(long id, Long morador) {
        var encomenda = encomendas.buscar(id, morador).orElseThrow(EncomendaService::naoEncontrada);
        return new Detalhe(encomenda, morador == null ? eventos.listar(id) : null);
    }

    public List<Destinatario> destinatarios() {
        return destinatarios.listar();
    }

    @Transactional
    public Criada registrar(Registro dados, long autor) {
        String transportadora = campo(dados.transportadora(), 100, true);
        String rastreio = campo(dados.rastreio(), 100, false);
        String descricao = campo(dados.descricao(), 500, false);
        if (!destinatarios.valido(dados.unidadeId(), dados.moradorId())) {
            throw invalido("Selecione um morador vinculado a uma unidade ativa.");
        }
        var agora = OffsetDateTime.now(FORTALEZA);
        long id = encomendas.inserir(dados.unidadeId(), dados.moradorId(), autor, agora, transportadora, rastreio, descricao);
        eventos.inserir(id, autor, agora, "RECEBIMENTO", null, null);
        eventos.inserir(id, autor, agora, Estado.AGUARDANDO_RETIRADA.name(), null, null);
        notificacoes.inserir(id, agora, "Nova encomenda recebida");
        eventos.inserir(id, autor, agora, "NOTIFICACAO", null, null);
        return new Criada(id);
    }

    @Transactional
    public void encerrar(long id, Encerramento dados, long autor) {
        Estado estado = dados.estado();
        if (estado == null || estado == Estado.AGUARDANDO_RETIRADA) throw invalido("Estado inválido.");
        String responsavel = campo(dados.responsavel(), 120, estado != Estado.CANCELADA);
        String observacao = campo(dados.observacao(), 500, estado != Estado.RETIRADA);
        var agora = OffsetDateTime.now(FORTALEZA);
        if (!encomendas.encerrar(id, estado, agora)) {
            if (encomendas.buscar(id, null).isEmpty()) throw naoEncontrada();
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta encomenda já foi encerrada.");
        }
        eventos.inserir(id, autor, agora, estado.name(), responsavel, observacao);
        if (estado == Estado.RETIRADA) notificacoes.inserir(id, agora, "Retirada confirmada");
    }

    private static String campo(String valor, int limite, boolean obrigatorio) {
        String texto = valor == null ? "" : valor.strip();
        if (texto.length() > limite || obrigatorio && texto.isEmpty()) {
            throw invalido("Confira os campos obrigatórios e o tamanho dos textos.");
        }
        return texto;
    }

    private static ResponseStatusException invalido(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    private static ResponseStatusException naoEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Encomenda não encontrada.");
    }
}