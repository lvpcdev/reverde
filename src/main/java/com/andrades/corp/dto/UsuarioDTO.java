package com.andrades.corp.dto;

public class UsuarioDTO {
    public record UsuarioRequestDTO(
            String nome,
            String email,
            String telefone,
            String senha
    ){}
    public record UsuarioResponseDTO(
            Long codigo,
            String nome,
            String email,
            String telefone,
            String senha
    ){}
}
