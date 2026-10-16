package com.andrades.corp.dto;

public final class FornecedorDTO {
    public record FornecedorRequestDTO(
            String nome,
            String endereco,
            String telefone,
            String cnpj
    ){}
    public record FornecedorResponseDTO(
            Long codigo,
            String nome,
            String endereco,
            String telefone,
            String cnpj
    ){}
}
