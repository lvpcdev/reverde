package com.andrades.corp.repository;

import com.andrades.corp.entities.Residuo;
import com.andrades.corp.enums.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface ResiduoRepository extends JpaRepository<Residuo, Long> {
    @Query (
            "SELECT r "
            + "FROM Residuo r "
            + "WHERE MOD(r.id, 5) = :categoriaId"
    )
    List<Residuo> listarPorCategoria(@Param("categoriaId") Integer categoriaId);

    @Query (
            "SELECT MAX(r.id) "
            + "FROM Residuo r "
            + "WHERE MOD(r.id, 5) = :categoriaId "
    )
    Long buscarUltimoIdDaCategoria(@Param("categoriaId") Integer categoriaId);

    List<Residuo> findBySituacao(Situacao situacao);
}
