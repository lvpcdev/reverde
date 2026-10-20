package com.andrades.corp.repository;

import com.andrades.corp.entities.PedidoVendaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PedidoVendaRepository extends JpaRepository<PedidoVendaEntity, UUID> {
}