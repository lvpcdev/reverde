package com.andrades.corp.service;

import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.entities.Usuario;
import com.andrades.corp.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioResponseDTO cadastrarUsuario(UsuarioRequestDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setTelefone(dto.telefone());
        usuario.setSenha(dto.senha());
        return toDto(usuarioRepository.save(usuario));
    }

    public void removerUsuario(Long codigo) {
        Usuario usuarioExistente = usuarioRepository.findById(codigo).orElseThrow(() -> new IllegalArgumentException("Usuario não encontrado."));
        usuarioRepository.deleteById(codigo);
    }

    public UsuarioResponseDTO atualizarUsuario(UsuarioRequestDTO dto, Long codigo) {
        Usuario usuarioExistente = usuarioRepository.findById(codigo).orElseThrow(() -> new IllegalArgumentException("Usuario não encontrado."));
        usuarioExistente.setNome(dto.nome());
        usuarioExistente.setEmail(dto.email());
        usuarioExistente.setTelefone(dto.telefone());
        usuarioExistente.setSenha(dto.senha());
        return toDto(usuarioRepository.save(usuarioExistente));
    }

    public UsuarioResponseDTO buscarUsuarioPorCodigo(Long codigo) {
        Usuario usuarioExistente = usuarioRepository.findById(codigo).orElseThrow(() -> new IllegalArgumentException("Usuario não encontrado."));
        return toDto(usuarioExistente);
    }

    public List<UsuarioResponseDTO> listarUsuarios() {
        return usuarioRepository.findAll().stream().map(this::toDto).toList();
    }


    private UsuarioResponseDTO toDto(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getCodigo(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getSenha()
        );
    }

}
