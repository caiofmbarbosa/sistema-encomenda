package br.edu.portaria.entity;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.time.OffsetDateTime;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Encomenda(long id, String unidade, String morador, String transportadora,
                        String rastreio, String descricao, Estado estado,
                        OffsetDateTime recebidoEm, OffsetDateTime encerradoEm, String recebidoPor) {
    public enum Estado { AGUARDANDO_RETIRADA, RETIRADA, DEVOLVIDA, CANCELADA }
}