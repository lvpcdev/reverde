package com.andrades.corp.service;

import com.andrades.corp.dto.ClienteDTO.*;
import com.andrades.corp.entities.Pessoa;
import com.andrades.corp.entities.PessoaFisica;
import com.andrades.corp.entities.PessoaJuridica;
import com.andrades.corp.enums.TipoPessoa;
import com.andrades.corp.repository.PessoaFisicaRepository;
import com.andrades.corp.repository.PessoaJuridicaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Optional;

@Service
public class ClienteService {
    private final PessoaFisicaRepository pessoaFisicaRepository;
    private final PessoaJuridicaRepository pessoaJuridicaRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(PessoaFisicaRepository pessoaFisicaRepository, PessoaJuridicaRepository pessoaJuridicaRepository, PasswordEncoder passwordEncoder) {
        this.pessoaFisicaRepository = pessoaFisicaRepository;
        this.pessoaJuridicaRepository = pessoaJuridicaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO login(LoginClienteRequestDTO dto) {
        Pessoa pessoa = autenticar(dto.documento(), dto.senha());
        return toDTO(pessoa);
    }

    public Pessoa autenticar(String documento, String senha) {
        Pessoa pessoa = buscarPorDocumento(documento);

        if (pessoa == null || !passwordEncoder.matches(senha, pessoa.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Documento ou senha inválidos.");
        }

        if (!pessoa.estaAtivo()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Cadastro inativo.");
        }

        return pessoa;
    }

    private Pessoa buscarPorDocumento(String documento) {
        String cpf = documento.replaceAll("\\D", "");
        Optional<PessoaFisica> pessoaFisica = pessoaFisicaRepository.findByCpf(cpf);
        if (pessoaFisica.isPresent()) return pessoaFisica.get();

        String cnpj = documento.replaceAll("[^0-9A-Za-z]", "").toUpperCase(Locale.ROOT);
        return pessoaJuridicaRepository.findByCnpj(cnpj).orElse(null);
    }

    private ClienteResponseDTO toDTO(Pessoa pessoa) {
        if (pessoa instanceof PessoaFisica pf) {
            return new ClienteResponseDTO(pessoa.getId(), pessoa.getNome(), pf.getCpf(), TipoPessoa.FISICA);
        }

        PessoaJuridica pj = (PessoaJuridica) pessoa;

        return new ClienteResponseDTO(pessoa.getId(), pessoa.getNome(), pj.getCnpj(), TipoPessoa.JURIDICA);

    }
}
