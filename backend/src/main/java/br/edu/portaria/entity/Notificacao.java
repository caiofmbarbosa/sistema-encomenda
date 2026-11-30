package br.edu.portaria.entity;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.time.OffsetDateTime;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Notificacao(long id, long encomendaId, OffsetDateTime momento, String mensagem, boolean lida) {}