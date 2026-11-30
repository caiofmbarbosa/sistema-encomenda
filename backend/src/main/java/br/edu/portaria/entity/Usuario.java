package br.edu.portaria.entity;

public record Usuario(long id, String login, String nome, String senha, Perfil perfil) {
    public enum Perfil { PORTARIA, MORADOR, ADMIN }
}