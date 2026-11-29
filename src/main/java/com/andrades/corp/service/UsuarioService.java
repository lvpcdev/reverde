package com.andrades.corp.service;

import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.entities.Usuario;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.enums.Perfil;
import com.andrades.corp.enums.Situacao;
import com.andrades.corp.repository.UsuarioRepository;
import com.andrades.corp.security.JWTService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JWTService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioResponseDTO criar(CriarUsuarioRequestDTO dto) {
        exigirAdministrador(dto.autorizacao().cpf(), dto.autorizacao().senha());

        String cpf = normalizarCpf(dto.usuario().cpf());

        usuarioRepository.findByCpf(cpf).ifPresent(existente -> {
            String mensagem = existente.estaAtivo()
                    ? "Já existe um usuário com este CPF."
                    : "Já existem um usuário com este CPF, mas a conta está inativa. Reative-a.";
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
        });

        Usuario usuario = new Usuario();
        usuario.setCpf(cpf);
        usuario.setNome(dto.usuario().nome());
        usuario.setTelefone(dto.usuario().telefone());
        usuario.setSenha(passwordEncoder.encode(dto.usuario().senha()));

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
    public List<UsuarioResponseDTO> listarInativos() {
        return usuarioRepository.findBySituacao(Situacao.INATIVO).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public LoginUsuarioResponseDTO autenticar(LoginRequestDTO dto) {
        Usuario usuario = conferirCredenciais(dto.cpf(), dto.senha());
        String token = jwtService.gerar(usuario.getId(), Papel.valueOf(usuario.getPerfil().name()));
        return new LoginUsuarioResponseDTO(usuario.getId(), usuario.getCpf(), usuario.getNome(), usuario.getTelefone(), usuario.getPerfil(), token);
    }

    public Usuario exigirAdministrador(String cpf, String senha) {
        Usuario usuario = conferirCredenciais(cpf, senha);
        if (usuario.getPerfil() != Perfil.ADMINISTRADOR) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente perfis administradores podem executar essa ação.");
        return usuario;
    }

    public Usuario exigirUsuarioAtivo(String cpf, String senha) {
        return conferirCredenciais(cpf, senha);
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
    public void anonimizar(Long id, AnonimizarRequestDTO dto) {
        Usuario usuarioAdministrador = exigirAdministrador(dto.cpf(), dto.senha());
        if (usuarioAdministrador.getId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "O administrador não pode anonimizar a própria conta.");

        if (dto.solicitanteId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é possível anonimizar a própria conta.");
        Usuario usuario = buscarUsuario(id);
        usuario.anonimizar();
        usuarioRepository.save(usuario);
    }

    @Transactional
    public UsuarioResponseDTO alterarPerfil(Long id, AlterarPerfilRequestDTO dto) {
        Usuario usuarioAdministrador = exigirAdministrador(dto.cpf(), dto.senha());
        if (usuarioAdministrador.getId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "O administrador não pode mudar a própria conta.");

        Usuario usuario = buscarUsuario(id);
        usuario.alterarPerfil(dto.perfil());
        return toDTO(usuarioRepository.save(usuario));
    }


    private void atualizarDados(Usuario usuario, UsuarioRequestDTO dto, String cpf) {
        if (!usuario.estaAtivo()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Só é possível alterar usuários ativos.");
        usuario.setCpf(cpf);
        usuario.setNome(dto.nome());
        usuario.setSenha(passwordEncoder.encode(dto.senha()));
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
                usuario.getTelefone(),
                usuario.getPerfil()
        );
    }

    private String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }

    private Usuario conferirCredenciais(String cpf, String senha) {
        Usuario usuario = usuarioRepository.findByCpf(normalizarCpf(cpf)).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "CPF ou senha inválidos."));

        if (!passwordEncoder.matches(senha, usuario.getSenha()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "CPF ou senha inválidos.");

        if (!usuario.estaAtivo()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário inativo.");
        }

        return usuario;
    }

}
