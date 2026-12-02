package com.andrades.corp.repository;

import com.andrades.corp.entities.BaixaEstoque;
import org.springframework.data.repository.Repository;

import java.util.List;

@org.springframework.stereotype.Repository
public interface BaixaEstoqueRepository extends Repository<BaixaEstoque, Long> {
    BaixaEstoque save(BaixaEstoque baixaEstoque);

    List<BaixaEstoque> findAllByOrderByDataHoraDescIdDesc();

    List<BaixaEstoque> findByResiduoIdOrderByDataHoraDescIdDesc(Long residuoId);
}
