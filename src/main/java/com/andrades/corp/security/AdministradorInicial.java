package com.andrades.corp.security;

import com.andrades.corp.entities.Usuario;
import com.andrades.corp.enums.Perfil;
import com.andrades.corp.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdministradorInicial {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String cpf;
    private final String nome;
    private final String senha;

    public AdministradorInicial(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, @Value("${app.admin.cpf}") String cpf,@Value("${app.admin.nome}") String nome,@Value("${app.admin.senha}") String senha) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.cpf = cpf;
        this.nome = nome;
        this.senha = senha;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void criarContaPadrao() {
        if (usuarioRepository.existsByContaDoSistemaTrue()) return;
        Usuario usuario = new Usuario();
        usuario.setCpf(cpf);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setNome(nome);
        usuario.alterarPerfil(Perfil.ADMINISTRADOR);
        usuario.setContaDoSistema(true);
        usuarioRepository.save(usuario);
    }
}
