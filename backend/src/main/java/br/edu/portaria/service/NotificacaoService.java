package br.edu.portaria.service;

import br.edu.portaria.entity.Notificacao;
import br.edu.portaria.repository.NotificacaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService {
    private final NotificacaoRepository notificacoes;

    public NotificacaoService(NotificacaoRepository notificacoes) {
        this.notificacoes = notificacoes;
    }

    public List<Notificacao> listar(long morador) {
        return notificacoes.listar(morador);
    }

    public void marcarComoLidas(long morador, List<Long> ids) {
        notificacoes.ler(morador, ids);
    }
}