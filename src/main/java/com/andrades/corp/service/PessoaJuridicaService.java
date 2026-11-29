package com.andrades.corp.service;

import com.andrades.corp.dto.PessoaJuridicaDTO.*;
import com.andrades.corp.entities.PessoaJuridica;
import com.andrades.corp.enums.Situacao;
import com.andrades.corp.repository.PessoaJuridicaRepository;
import com.andrades.corp.security.Autenticado;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

@Service
public class PessoaJuridicaService {

    private final PessoaJuridicaRepository pessoaJuridicaRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioService usuarioService;
    private final ClienteService clienteService;

    private static final String ALFABETO = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int TAMANHO_SENHA = 10;

    private final SecureRandom random = new SecureRandom();

    public PessoaJuridicaService(PessoaJuridicaRepository pessoaJuridicaRepository, PasswordEncoder passwordEncoder, UsuarioService usuarioService, ClienteService clienteService) {
        this.pessoaJuridicaRepository = pessoaJuridicaRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioService = usuarioService;
        this.clienteService = clienteService;
    }

    @Transactional
    public PessoaJuridicaCriadaResponseDTO criar(PessoaJuridicaRequestDTO dto, Autenticado autenticado) {
        usuarioService.exigirUsuarioAtivo(autenticado);
        String cnpj = normalizarCnpj(dto.cnpj());

        pessoaJuridicaRepository.findByCnpj(cnpj).ifPresent(existente -> {
            String mensagem = existente.estaAtivo()
                    ? "Já existe uma pessoa jurídica com este CNPJ."
                    : "Já existe uma pessoa jurídica com este CNPJ, mas o cadastro está inativo. Reative-o.";
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
        });

        String senha = gerarSenhaProvisoria();

        PessoaJuridica pessoaJuridica = new PessoaJuridica();
        pessoaJuridica.setSenha(passwordEncoder.encode(senha));
        pessoaJuridica.setNome(dto.nome());
        pessoaJuridica.setTelefone(dto.telefone());
        pessoaJuridica.setEndereco(dto.endereco());
        pessoaJuridica.setCnpj(cnpj);
        pessoaJuridica.setRazaoSocial(dto.razaoSocial());

        return new PessoaJuridicaCriadaResponseDTO(toDTO(pessoaJuridicaRepository.save(pessoaJuridica)), senha);
    }

    @Transactional
    public SenhaProvisoriaResponseDTO redefinirSenha(Long id, Autenticado autenticado) {
        usuarioService.exigirAdministrador(autenticado);
        PessoaJuridica pessoaJuridica = buscarPessoaJuridica(id);
        if (!pessoaJuridica.estaAtivo()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Só é possível redefinir senha de cadastros ativos.");
        String senha = gerarSenhaProvisoria();
        pessoaJuridica.setSenha(passwordEncoder.encode(senha));

        pessoaJuridicaRepository.save(pessoaJuridica);
        return new SenhaProvisoriaResponseDTO(senha);
    }

    @Transactional
    public PessoaJuridicaResponseDTO atualizar(PessoaJuridicaRequestDTO dto, Long id, Autenticado autenticado) {
        clienteService.exigirClienteAtivo(autenticado);
        clienteService.exigirProprio(autenticado, id);

        PessoaJuridica pessoaJuridica = buscarPessoaJuridica(id);
        String cnpj = normalizarCnpj(dto.cnpj());
        if (pessoaJuridicaRepository.existsByCnpjAndIdNot(cnpj, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma pessoa jurídica com este CNPJ.");
        atualizarDados(pessoaJuridica, dto, cnpj);
        return toDTO(pessoaJuridicaRepository.save(pessoaJuridica));
    }

    @Transactional(readOnly = true)
    public PessoaJuridicaResponseDTO buscarPorId(Long id, Autenticado autenticado) {
        clienteService.exigirProprio(autenticado, id);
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

    private String gerarSenhaProvisoria() {
        StringBuilder senha = new StringBuilder(TAMANHO_SENHA);
        for (int i = 0; i < TAMANHO_SENHA; i++) {
            senha.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        }
        return senha.toString();
    }
}
