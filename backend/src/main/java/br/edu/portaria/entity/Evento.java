package br.edu.portaria.entity;

import java.time.OffsetDateTime;

public record Evento(OffsetDateTime momento, String tipo, String autor, String responsavel, String observacao) {}