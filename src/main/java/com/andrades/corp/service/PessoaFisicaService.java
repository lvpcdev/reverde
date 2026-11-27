package com.andrades.corp.service;

import com.andrades.corp.dto.PessoaFisicaDTO.*;
import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.entities.Pessoa;
import com.andrades.corp.entities.PessoaFisica;
import com.andrades.corp.enums.Situacao;
import com.andrades.corp.repository.PessoaFisicaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PessoaFisicaService {
    private final PessoaFisicaRepository pessoaFisicaRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final ClienteService clienteService;

    public PessoaFisicaService(PessoaFisicaRepository pessoaFisicaRepository, UsuarioService usuarioService, PasswordEncoder passwordEncoder, ClienteService clienteService) {
        this.pessoaFisicaRepository = pessoaFisicaRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.clienteService = clienteService;
    }

    @Transactional
    public PessoaFisicaResponseDTO criar(PessoaFisicaCadastroRequestDTO dto) {
        String cpf = normalizarCpf(dto.cpf());

        pessoaFisicaRepository.findByCpf(cpf).ifPresent(existente -> {
            String mensagem = existente.estaAtivo()
                    ? "Já existe uma pessoa física com este CPF."
                    : "Já existe uma pessoa física com este CPF, mas o cadastro está inativo. Reative-o.";
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
        });

        PessoaFisica pessoaFisica = new PessoaFisica();
        pessoaFisica.setNome(dto.nome());
        pessoaFisica.setTelefone(dto.telefone());
        pessoaFisica.setEndereco(dto.endereco());
        pessoaFisica.setCpf(cpf);
        pessoaFisica.setSenha(passwordEncoder.encode(dto.senha()));
        pessoaFisica.setDataNascimento(dto.dataNascimento());

        return toDTO(pessoaFisicaRepository.save(pessoaFisica));
    }

    @Transactional
    public PessoaFisicaResponseDTO atualizar(AtualizarPessoaFisicaRequestDTO dto, Long id) {

        Pessoa autenticada = clienteService.autenticar(
                dto.autorizacao().documento(), dto.autorizacao().senha());

        if (!autenticada.getId().equals(id))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você só pode alterar os seus próprios dados.");


        PessoaFisica pessoaFisica = buscarPessoaFisica(id);
        String cpf = normalizarCpf(dto.dados().cpf());
        if (pessoaFisicaRepository.existsByCpfAndIdNot(cpf, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma pessoa física com este CPF.");
        atualizarDados(pessoaFisica, dto.dados(), cpf);
        return toDTO(pessoaFisicaRepository.save(pessoaFisica));
    }

    @Transactional(readOnly = true)
    public PessoaFisicaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarPessoaFisica(id));
    }

    @Transactional(readOnly = true)
    public List<PessoaFisicaResponseDTO> listarTodos() {
        return pessoaFisicaRepository.findBySituacao(Situacao.ATIVO).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<PessoaFisicaResponseDTO> listarInativos() {
        return pessoaFisicaRepository.findBySituacao(Situacao.INATIVO).stream().map(this::toDTO).toList();
    }

    @Transactional
    public void inativar(Long id) {
        PessoaFisica pessoaFisica = buscarPessoaFisica(id);
        pessoaFisica.inativar();
        pessoaFisicaRepository.save(pessoaFisica);
    }

    @Transactional
    public void reativar(Long id) {
        PessoaFisica pessoaFisica = buscarPessoaFisica(id);
        pessoaFisica.reativar();
        pessoaFisicaRepository.save(pessoaFisica);
    }

    @Transactional
    public void anonimizar(Long id, AutorizacaoRequestDTO dto) {
        usuarioService.exigirAdministrador(dto.cpf(), dto.senha());

        PessoaFisica pessoaFisica = buscarPessoaFisica(id);
        pessoaFisica.anonimizar();
        pessoaFisicaRepository.save(pessoaFisica);
    }

    private void atualizarDados(PessoaFisica pessoaFisica, PessoaFisicaRequestDTO dto, String cpf) {
        if (!pessoaFisica.estaAtivo()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Só é possível alterar cadastros ativos");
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
