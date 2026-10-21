package com.andrades.corp.service;

import com.andrades.corp.entities.PessoaFisica;
import com.andrades.corp.repository.PessoaFisicaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.andrades.corp.dto.PessoaFisicaDTO.PessoaFisicaResponseDTO;
import com.andrades.corp.dto.PessoaFisicaDTO.PessoaFisicaRequestDTO;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PessoaFisicaService {
    private final PessoaFisicaRepository pessoaFisicaRepository;

    public PessoaFisicaService(PessoaFisicaRepository pessoaFisicaRepository) {
        this.pessoaFisicaRepository = pessoaFisicaRepository;
    }

    @Transactional
    public PessoaFisicaResponseDTO criar(PessoaFisicaRequestDTO dto) {
        String cpf = normalizarCpf(dto.cpf());

        if (pessoaFisicaRepository.existsByCpf(cpf))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma pessoa física com este CPF.");

        PessoaFisica pessoaFisica = new PessoaFisica();
        pessoaFisica.setNome(dto.nome());
        pessoaFisica.setTelefone(dto.telefone());
        pessoaFisica.setEndereco(dto.endereco());
        pessoaFisica.setCpf(cpf);
        pessoaFisica.setDataNascimento(dto.dataNascimento());

        return toDTO(pessoaFisicaRepository.save(pessoaFisica));
    }

    @Transactional
    public PessoaFisicaResponseDTO atualizar(PessoaFisicaRequestDTO dto, Long id) {
        PessoaFisica pessoaFisica = buscarPessoaFisica(id);
        String cpf = normalizarCpf(dto.cpf());
        if (pessoaFisicaRepository.existsByCpfAndIdNot(cpf, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma pessoa física com este CPF.");
        atualizarDados(pessoaFisica, dto, cpf);
        return toDTO(pessoaFisicaRepository.save(pessoaFisica));
    }

    @Transactional(readOnly = true)
    public PessoaFisicaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarPessoaFisica(id));
    }

    @Transactional(readOnly = true)
    public List<PessoaFisicaResponseDTO> listarTodos() {
        return pessoaFisicaRepository.findAll().stream().map(this::toDTO).toList();
    }

    private void atualizarDados(PessoaFisica pessoaFisica, PessoaFisicaRequestDTO dto, String cpf) {
        pessoaFisica.setCpf(cpf);
        pessoaFisica.setNome(dto.nome());
        pessoaFisica.setTelefone(dto.telefone());
        pessoaFisica.setEndereco(dto.endereco());
        pessoaFisica.setDataNascimento(dto.dataNascimento());
    }

    private PessoaFisica buscarPessoaFisica(Long id) {
        return pessoaFisicaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa física não encontrada."));
    }

    private PessoaFisicaResponseDTO toDTO(PessoaFisica pessoaFisica) {
        return new PessoaFisicaResponseDTO(
                pessoaFisica.getId(),
                pessoaFisica.getNome(),
                pessoaFisica.getTelefone(),
                pessoaFisica.getEndereco(),
                pessoaFisica.getCpf(),
                pessoaFisica.getDataNascimento()
        );
    }

    private String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }
}
