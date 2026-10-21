package com.andrades.corp.repository;

import com.andrades.corp.entities.PedidoColeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoColetaRepository extends JpaRepository<PedidoColeta, Long> {
}
