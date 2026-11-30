package br.edu.portaria.dto;

import br.edu.portaria.entity.Encomenda;
import br.edu.portaria.entity.Evento;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

public final class EncomendaDto {
    private EncomendaDto() {}

    public record Registro(long unidadeId, long moradorId, String transportadora, String rastreio, String descricao) {}
    public record Encerramento(Encomenda.Estado estado, String responsavel, String observacao) {}
    public record Criada(long id) {}
    public record Detalhe(@JsonUnwrapped Encomenda encomenda, @JsonInclude(JsonInclude.Include.NON_NULL) List<Evento> historico) {}
}