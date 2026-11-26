package com.andrades.corp.repository;

import com.andrades.corp.entities.PontoColeta;
import com.andrades.corp.enums.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PontoColetaRepository extends JpaRepository <PontoColeta, Long> {
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
    List<PontoColeta> findBySituacao(Situacao situacao);
    Optional<PontoColeta> findByNomeIgnoreCase(String nome);
}
