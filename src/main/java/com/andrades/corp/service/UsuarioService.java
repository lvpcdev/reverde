package com.andrades.corp.service;

import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.entities.Usuario;
import com.andrades.corp.enums.Situacao;
import com.andrades.corp.repository.UsuarioRepository;
import com.andrades.corp.security.Criptografia;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final Criptografia criptografia;
    private final int chave;

    public UsuarioService(@Value("${app.criptografia.chave}") int chave, Criptografia criptografia, UsuarioRepository usuarioRepository) {
        this.chave = chave;
        this.criptografia = criptografia;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dto) {
        String cpf = normalizarCpf(dto.cpf());

        usuarioRepository.findByCpf(cpf).ifPresent(existente -> {
            String mensagem = existente.estaAtivo()
                    ? "Já existe um usuário com este CPF."
                    : "Já existem um usuário com este CPF, mas a conta está inativa. Reative-a.";
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
        });


        Usuario usuario = new Usuario();
        usuario.setCpf(cpf);
        usuario.setNome(dto.nome());
        usuario.setTelefone(dto.telefone());
        usuario.setSenha(criptografia.criptografar(dto.senha(), chave));

        return toDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponseDTO atualizar(UsuarioRequestDTO dto, Long id) {
        Usuario usuario = buscarUsuario(id);
        String cpf = normalizarCpf(dto.cpf());
        if (usuarioRepository.existsByCpfAndIdNot(cpf, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com este CPF.");
        atualizarDados(usuario, dto, cpf);
        return toDTO(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        return toDTO(buscarUsuario(id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findBySituacao(Situacao.ATIVO).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO autenticar(LoginRequestDTO dto) {
        String cpf = normalizarCpf(dto.cpf());
        Usuario usuario = usuarioRepository.findByCpf(cpf).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "CPF ou senha inválidos."));


        if (!usuario.getSenha().equals(criptografia.criptografar(dto.senha(), chave)))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "CPF ou senha inválidos.");

        if (!usuario.estaAtivo()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário inativo.");
        }

        return toDTO(usuario);
    }

    @Transactional
    public void inativar(Long id) {
        Usuario usuario = buscarUsuario(id);
        usuario.inativar();
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void reativar(Long id) {
        Usuario usuario = buscarUsuario(id);
        usuario.reativar();
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = buscarUsuario(id);
        usuario.anonimizar();
        usuarioRepository.save(usuario);
    }

    private void atualizarDados(Usuario usuario, UsuarioRequestDTO dto, String cpf) {
        if (!usuario.estaAtivo()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Só é possível alterar usuários ativos.");
        usuario.setCpf(cpf);
        usuario.setNome(dto.nome());
        usuario.setSenha(criptografia.criptografar(dto.senha(), chave));
        usuario.setTelefone(dto.telefone());
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private UsuarioResponseDTO toDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getCpf(),
                usuario.getNome(),
                usuario.getTelefone()
        );
    }

    private String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }

}
