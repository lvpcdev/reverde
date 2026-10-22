package com.andrades.corp.service;

import com.andrades.corp.dto.PedidoColetaDTO.PedidoColetaItemRequestDTO;
import com.andrades.corp.dto.PedidoColetaDTO.PedidoColetaItemResponseDTO;
import com.andrades.corp.dto.PedidoColetaDTO.PedidoColetaRequestDTO;
import com.andrades.corp.dto.PedidoColetaDTO.PedidoColetaResponseDTO;
import com.andrades.corp.entities.*;
import com.andrades.corp.entities.PedidoColeta.Status;
import com.andrades.corp.repository.PedidoColetaRepository;
import com.andrades.corp.repository.PessoaRepository;
import com.andrades.corp.repository.ResiduoRepository;
import com.andrades.corp.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class PedidoColetaService {

    private final PedidoColetaRepository pedidoColetaRepository;
    private final ResiduoRepository residuoRepository;
    private final PessoaRepository pessoaRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoColetaService(PedidoColetaRepository pedidoColetaRepository, ResiduoRepository residuoRepository, PessoaRepository pessoaRepository, UsuarioRepository usuarioRepository) {
        this.pedidoColetaRepository = pedidoColetaRepository;
        this.residuoRepository = residuoRepository;
        this.pessoaRepository = pessoaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PedidoColetaResponseDTO criar(PedidoColetaRequestDTO dto) {
        PedidoColeta pedido = new PedidoColeta();
        atualizarDados(pedido, dto);
        pedido.setStatus(Status.PENDENTE);
        return toDTO(pedidoColetaRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoColetaResponseDTO> listarTodos() {
        return pedidoColetaRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public PedidoColetaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarPedido(id));
    }

    @Transactional
    public PedidoColetaResponseDTO atualizar(Long id, PedidoColetaRequestDTO dto) {
        PedidoColeta pedido = buscarPedido(id);
        Status statusAtual = pedido.getStatus();

        if (!statusAtual.podeIrPara(dto.status()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, String.format("Não é possível mudar o status de %s para %s.", statusAtual, dto.status()));

        Map<Long, Integer> efeitoAntes = calcularEfeito(pedido);

        atualizarDados(pedido, dto);
        pedido.setStatus(dto.status());

        Map<Long, Integer> efeitoDepois = calcularEfeito(pedido);

        aplicarDiferenca(efeitoAntes, efeitoDepois);
        return toDTO(pedidoColetaRepository.save(pedido));
    }

    @Transactional
    public void excluir(Long id) {
        PedidoColeta pedido = buscarPedido(id);
        Map<Long, Integer> efeitoAtual = calcularEfeito(pedido);
        aplicarDiferenca(efeitoAtual, Map.of());
        pedidoColetaRepository.delete(pedido);
    }

    private PedidoColeta buscarPedido(Long id) {
        return pedidoColetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido de coleta não encontrado."));
    }

    private Residuo buscarResiduo(Long id) {
        return residuoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resíduo não encontrado."));
    }

    private Pessoa buscarPessoa(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrado."));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrada."));
    }

    private void atualizarDados(PedidoColeta pedido, PedidoColetaRequestDTO dto) {
        pedido.setPessoa(buscarPessoa(dto.pessoaId()));
        pedido.setUsuario(buscarUsuario(dto.usuarioId()));
        pedido.setDataDesejada(dto.dataDesejada());

        List<PedidoColetaItem> itens = dto.itens().stream()
                .map(this::criarItem)
                .toList();
        pedido.substituirItens(itens);
    }

    private PedidoColetaItem criarItem(PedidoColetaItemRequestDTO dto) {
        PedidoColetaItem item = new PedidoColetaItem();
        item.setResiduo(buscarResiduo(dto.residuoId()));
        item.setQuantidade(dto.quantidade());
        return item;
    }

    private void aplicarDiferenca(Map<Long, Integer> efeitoAntes, Map<Long, Integer> efeitoDepois) {
        Set<Long> chaves = new HashSet<>();
        chaves.addAll(efeitoAntes.keySet());
        chaves.addAll(efeitoDepois.keySet());

        int diferenca;
        for (Long chave : chaves) {
            diferenca = efeitoDepois.getOrDefault(chave, 0) - efeitoAntes.getOrDefault(chave, 0);

            if (diferenca > 0) buscarResiduo(chave).adicionarEstoque(diferenca);
            if (diferenca < 0) buscarResiduo(chave).removerEstoque(Math.abs(diferenca));
        }
    }

    private Map<Long, Integer> calcularEfeito(PedidoColeta pedido) {
        Map<Long, Integer> dict = new HashMap<>();

        if (!pedido.getStatus().equals(Status.CONCLUIDO)) return dict;

        for (PedidoColetaItem item : pedido.getItens()) {
            dict.merge(item.getResiduo().getId(), item.getQuantidade(), Integer::sum);
        }

        return dict;
    }

    private PedidoColetaResponseDTO toDTO(PedidoColeta pedido) {
        List<PedidoColetaItemResponseDTO> itens = pedido.getItens().stream()
                .map(item -> new PedidoColetaItemResponseDTO(
                        item.getId(),
                        item.getResiduo().getId(),
                        item.getQuantidade()
                ))
                .toList();

        return new PedidoColetaResponseDTO(
                pedido.getId(),
                pedido.getPessoa().getId(),
                pedido.getUsuario().getId(),
                pedido.getDataDesejada(),
                pedido.getStatus(),
                itens
        );
    }
}
