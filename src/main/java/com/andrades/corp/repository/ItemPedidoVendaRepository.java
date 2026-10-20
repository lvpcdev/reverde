package com.andrades.corp.repository;

import com.andrades.corp.entities.ItemPedidoVendaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ItemPedidoVendaRepository extends JpaRepository<ItemPedidoVendaEntity, UUID> {
}