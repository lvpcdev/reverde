package com.andrades.corp.repository;

import com.andrades.corp.entities.PessoaFisica;
import com.andrades.corp.enums.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PessoaFisicaRepository extends JpaRepository<PessoaFisica, Long> {
    boolean existsByCpfAndIdNot(String cpf, Long id);
    Optional<PessoaFisica> findByCpf(String cpf);
    List<PessoaFisica> findBySituacao(Situacao situacao);
}
