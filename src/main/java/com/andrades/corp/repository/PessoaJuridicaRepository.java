package com.andrades.corp.repository;

import com.andrades.corp.entities.PessoaJuridica;
import com.andrades.corp.enums.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PessoaJuridicaRepository extends JpaRepository<PessoaJuridica, Long> {
    boolean existsByCnpjAndIdNot(String cnpj, Long id);
    Optional<PessoaJuridica> findByCnpj(String cnpj);
    List<PessoaJuridica> findBySituacao(Situacao situacao);
}
