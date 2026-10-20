package com.andrades.corp.repository;

import com.andrades.corp.entities.PessoaFisica;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PessoaFisicaRepository extends JpaRepository<PessoaFisica, Long> {
    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIDNot(String cpf, Long id);
}
