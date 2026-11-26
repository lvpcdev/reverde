package com.andrades.corp.repository;

import com.andrades.corp.entities.Usuario;
import com.andrades.corp.enums.Perfil;
import com.andrades.corp.enums.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByCpfAndIdNot(String cpf, Long id);
    Optional<Usuario> findByCpf(String cpf);
    List<Usuario> findBySituacao(Situacao situacao);
    boolean existsByContaDoSistemaTrue();
}
