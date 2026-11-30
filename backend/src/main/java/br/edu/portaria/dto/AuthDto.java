package br.edu.portaria.dto;

import br.edu.portaria.entity.Usuario;

public final class AuthDto {
    private AuthDto() {}

    public record Login(String username, String password) {}
    public record Sessao(long id, String nome, Usuario.Perfil perfil) {}
    public record Token(String accessToken, Sessao usuario) {}
}