package com.andrades.corp.repository;

import com.andrades.corp.entities.BaixaEstoque;
import com.andrades.corp.enums.StatusBaixa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaixaEstoqueRepository extends JpaRepository<BaixaEstoque, Long> {
    List<BaixaEstoque> findAllByOrderByDataCriacaoDescIdDesc();

    List<BaixaEstoque> findByResiduoIdOrderByDataCriacaoDescIdDesc(Long residuoId);

    List<BaixaEstoque> findByStatusOrderByDataCriacaoDescIdDesc(StatusBaixa status);

    List<BaixaEstoque> findByResiduoIdAndStatusOrderByDataCriacaoDescIdDesc(Long residuoId, StatusBaixa status);
}
