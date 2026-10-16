package com.andrades.corp.service;

import com.andrades.corp.dto.FornecedorDTO.*;
import com.andrades.corp.entities.Fornecedor;
import com.andrades.corp.repository.FornecedorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository){
        this.fornecedorRepository = fornecedorRepository;
    }

    public FornecedorResponseDTO cadastrarFornecedor(FornecedorRequestDTO dto){
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(dto.nome());
        fornecedor.setEndereco(dto.endereco());
        fornecedor.setTelefone(dto.telefone());
        fornecedor.setCnpj(dto.cnpj());
        return toDTO(fornecedorRepository.save(fornecedor));
    }

    public void removerFornecedor(Long codigo){
        Fornecedor fornecedorExistente = fornecedorRepository.findById(codigo).orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));
        fornecedorRepository.deleteById(codigo);
    }

    public FornecedorResponseDTO atualizarFornecedor(FornecedorRequestDTO dto, Long codigo){
        Fornecedor fornecedorExistente = fornecedorRepository.findById(codigo).orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));
        fornecedorExistente.setNome(dto.nome());
        fornecedorExistente.setEndereco(dto.endereco());
        fornecedorExistente.setTelefone(dto.telefone());
        fornecedorExistente.setCnpj(dto.cnpj());
        return toDTO(fornecedorRepository.save(fornecedorExistente));
    }

    public FornecedorResponseDTO buscarFornecedorPorCodigo(Long codigo){
        Fornecedor fornecedorExistente = fornecedorRepository.findById(codigo).orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));
        return toDTO(fornecedorExistente);
    }

    public List<FornecedorResponseDTO> listarFornecedores(){
        return fornecedorRepository.findAll().stream().map(this::toDTO).toList();
    }

    private FornecedorResponseDTO toDTO(Fornecedor fornecedor){
        return new FornecedorResponseDTO(
                fornecedor.getCodigo(),
                fornecedor.getNome(),
                fornecedor.getEndereco(),
                fornecedor.getTelefone(),
                fornecedor.getCnpj()
        );
    }
}
