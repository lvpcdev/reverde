package com.andrades.corp.repository;

import com.andrades.corp.entities.Residuo;
import com.andrades.corp.enums.Categoria;
import com.andrades.corp.enums.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface ResiduoRepository extends JpaRepository<Residuo, Long> {
    List<Residuo> findByCategoriaAndSituacao(Categoria categoria, Situacao situacao);

    List<Residuo> findBySituacao(Situacao situacao);
}
