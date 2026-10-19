package com.andrades.corp.dto;

public final class UsuarioDTO {
    public record UsuarioRequestDTO(
            String nome,
            String telefone,
            String senha
    ){}
    public record UsuarioResponseDTO(
            Long codigo,
            String nome,
            String telefone,
            String senha
    ){}
}
