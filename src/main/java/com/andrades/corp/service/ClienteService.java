package com.andrades.corp.service;

import com.andrades.corp.dto.ClienteDTO.*;
import com.andrades.corp.entities.Pessoa;
import com.andrades.corp.entities.PessoaFisica;
import com.andrades.corp.entities.PessoaJuridica;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.enums.TipoPessoa;
import com.andrades.corp.repository.PessoaFisicaRepository;
import com.andrades.corp.repository.PessoaJuridicaRepository;
import com.andrades.corp.repository.PessoaRepository;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.JWTService;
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
    private final PessoaRepository pessoaRepository;
    private final JWTService jwtService;

    public ClienteService(PessoaFisicaRepository pessoaFisicaRepository, PessoaJuridicaRepository pessoaJuridicaRepository, PasswordEncoder passwordEncoder, PessoaRepository pessoaRepository, JWTService jwtService) {
        this.pessoaFisicaRepository = pessoaFisicaRepository;
        this.pessoaJuridicaRepository = pessoaJuridicaRepository;
        this.passwordEncoder = passwordEncoder;
        this.pessoaRepository = pessoaRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO login(LoginClienteRequestDTO dto) {
        Pessoa pessoa = autenticar(dto.documento(), dto.senha());
        String token = jwtService.gerar(pessoa.getId(), Papel.CLIENTE);
        return toDTO(pessoa, token);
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

    public Pessoa exigirClienteAtivo(Autenticado autenticado) {
        if (autenticado.papel() != Papel.CLIENTE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito a clientes.");
        }

        Pessoa pessoa = pessoaRepository.findById(autenticado.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));

        if (!pessoa.estaAtivo()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Cadastro inativo.");
        }

        return pessoa;
    }

    public void exigirProprio(Autenticado autenticado, Long id) {
        if (autenticado.papel() == Papel.CLIENTE && !autenticado.id().equals(id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você só pode acessar os seus próprios dados.");
        }
    }

    @Transactional
    public void trocarSenha(Autenticado autenticado, TrocarSenhaRequestDTO dto) {
        Pessoa pessoa = exigirClienteAtivo(autenticado);

        if (!passwordEncoder.matches(dto.senhaAtual(), pessoa.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Senha atual inválida.");
        }

        if (passwordEncoder.matches(dto.novaSenha(), pessoa.getSenha())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A nova senha deve ser diferente da atual.");
        }

        pessoa.setSenha(passwordEncoder.encode(dto.novaSenha()));
        pessoaRepository.save(pessoa);
    }

    private Pessoa buscarPorDocumento(String documento) {
        String cpf = documento.replaceAll("\\D", "");
        Optional<PessoaFisica> pessoaFisica = pessoaFisicaRepository.findByCpf(cpf);
        if (pessoaFisica.isPresent()) return pessoaFisica.get();

        String cnpj = documento.replaceAll("[^0-9A-Za-z]", "").toUpperCase(Locale.ROOT);
        return pessoaJuridicaRepository.findByCnpj(cnpj).orElse(null);
    }

    private ClienteResponseDTO toDTO(Pessoa pessoa, String token) {
        if (pessoa instanceof PessoaFisica pf) {
            return new ClienteResponseDTO(pessoa.getId(), pessoa.getNome(), pf.getCpf(), TipoPessoa.FISICA, token);
        }

        PessoaJuridica pj = (PessoaJuridica) pessoa;

        return new ClienteResponseDTO(pessoa.getId(), pessoa.getNome(), pj.getCnpj(), TipoPessoa.JURIDICA, token);

    }
}
