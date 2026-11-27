package com.andrades.corp.service;

import com.andrades.corp.dto.PessoaJuridicaDTO.PessoaJuridicaRequestDTO;
import com.andrades.corp.dto.PessoaJuridicaDTO.PessoaJuridicaResponseDTO;
import com.andrades.corp.entities.PessoaJuridica;
import com.andrades.corp.enums.Situacao;
import com.andrades.corp.repository.PessoaJuridicaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class PessoaJuridicaService {

    private final PessoaJuridicaRepository pessoaJuridicaRepository;

    public PessoaJuridicaService(PessoaJuridicaRepository pessoaJuridicaRepository) {
        this.pessoaJuridicaRepository = pessoaJuridicaRepository;
    }

    @Transactional
    public PessoaJuridicaResponseDTO criar(PessoaJuridicaRequestDTO dto) {
        String cnpj = normalizarCnpj(dto.cnpj());

        pessoaJuridicaRepository.findByCnpj(cnpj).ifPresent(existente -> {
            String mensagem = existente.estaAtivo()
                    ? "Já existe uma pessoa jurídica com este CNPJ."
                    : "Já existe uma pessoa jurídica com este CNPJ, mas o cadastro está inativo. Reative-o.";
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
        });

        PessoaJuridica pessoaJuridica = new PessoaJuridica();
        pessoaJuridica.setNome(dto.nome());
        pessoaJuridica.setTelefone(dto.telefone());
        pessoaJuridica.setEndereco(dto.endereco());
        pessoaJuridica.setCnpj(cnpj);
        pessoaJuridica.setRazaoSocial(dto.razaoSocial());

        return toDTO(pessoaJuridicaRepository.save(pessoaJuridica));
    }

    @Transactional
    public PessoaJuridicaResponseDTO atualizar(PessoaJuridicaRequestDTO dto, Long id) {
        PessoaJuridica pessoaJuridica = buscarPessoaJuridica(id);
        String cnpj = normalizarCnpj(dto.cnpj());
        if (pessoaJuridicaRepository.existsByCnpjAndIdNot(cnpj, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma pessoa jurídica com este CNPJ.");
        atualizarDados(pessoaJuridica, dto, cnpj);
        return toDTO(pessoaJuridicaRepository.save(pessoaJuridica));
    }

    @Transactional(readOnly = true)
    public PessoaJuridicaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarPessoaJuridica(id));
    }

    @Transactional(readOnly = true)
    public List<PessoaJuridicaResponseDTO> listarTodos() {
        return pessoaJuridicaRepository.findBySituacao(Situacao.ATIVO).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<PessoaJuridicaResponseDTO> listarInativos() {
        return pessoaJuridicaRepository.findBySituacao(Situacao.INATIVO).stream().map(this::toDTO).toList();
    }

    @Transactional
    public void inativar(Long id) {
        PessoaJuridica pessoaJuridica = buscarPessoaJuridica(id);
        pessoaJuridica.inativar();
        pessoaJuridicaRepository.save(pessoaJuridica);
    }

    @Transactional
    public void reativar(Long id) {
        PessoaJuridica pessoaJuridica = buscarPessoaJuridica(id);
        pessoaJuridica.reativar();
        pessoaJuridicaRepository.save(pessoaJuridica);
    }

    private void atualizarDados(PessoaJuridica pessoaJuridica, PessoaJuridicaRequestDTO dto, String cnpj) {
        if (!pessoaJuridica.estaAtivo()) throw  new ResponseStatusException(HttpStatus.CONFLICT, "Só é possível alterar cadastros ativos.");
        pessoaJuridica.setCnpj(cnpj);
        pessoaJuridica.setNome(dto.nome());
        pessoaJuridica.setTelefone(dto.telefone());
        pessoaJuridica.setEndereco(dto.endereco());
        pessoaJuridica.setRazaoSocial(dto.razaoSocial());
    }

    private PessoaJuridica buscarPessoaJuridica(Long id) {
        return pessoaJuridicaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa jurídica não encontrada."));
    }

    private PessoaJuridicaResponseDTO toDTO(PessoaJuridica pessoaJuridica) {
        return new PessoaJuridicaResponseDTO(
                pessoaJuridica.getId(),
                pessoaJuridica.getNome(),
                pessoaJuridica.getTelefone(),
                pessoaJuridica.getEndereco(),
                pessoaJuridica.getCnpj(),
                pessoaJuridica.getRazaoSocial()
        );
    }

    private String normalizarCnpj(String cnpj) {
        return cnpj.replaceAll("[^0-9A-Za-z]", "").toUpperCase(Locale.ROOT);
    }
}
