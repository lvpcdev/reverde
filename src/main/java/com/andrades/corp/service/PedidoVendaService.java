package com.andrades.corp.service;

import com.andrades.corp.dto.PedidoVendaDTO.*;
import com.andrades.corp.entities.*;
import com.andrades.corp.entities.PedidoVenda.Status;
import com.andrades.corp.repository.PedidoVendaRepository;
import com.andrades.corp.repository.PessoaRepository;
import com.andrades.corp.repository.ResiduoRepository;
import com.andrades.corp.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PedidoVendaService {

    private final PedidoVendaRepository pedidoVendaRepository;
    private final ResiduoRepository residuoRepository;
    private final PessoaRepository pessoaRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoVendaService(PedidoVendaRepository pedidoVendaRepository, ResiduoRepository residuoRepository, PessoaRepository pessoaRepository, UsuarioRepository usuarioRepository) {
        this.pedidoVendaRepository = pedidoVendaRepository;
        this.residuoRepository = residuoRepository;
        this.pessoaRepository = pessoaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PedidoVendaResponseDTO criar(PedidoVendaRequestDTO dto) {
        PedidoVenda pedido = new PedidoVenda();
        atualizarDados(pedido, dto);
        pedido.setStatus(Status.PENDENTE);
        pedido.setDataCriacao(LocalDateTime.now());
        return toDTO(pedidoVendaRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoVendaResponseDTO> listarTodos() {
        return pedidoVendaRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public PedidoVendaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarPedido(id));
    }

    @Transactional
    public PedidoVendaResponseDTO atualizar(Long id, PedidoVendaRequestDTO dto) {
        PedidoVenda pedido = buscarPedido(id);
        Status statusAtual = pedido.getStatus();

        if (!statusAtual.podeIrPara(dto.status()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, String.format("Não é possível mudar o status de %s para %s.", statusAtual, dto.status()));

        Map<Long, Integer> efeitosAntes = calcularEfeito(pedido);

        atualizarDados(pedido, dto);
        pedido.setStatus(dto.status());

        Map<Long, Integer> efeitosDepois = calcularEfeito(pedido);

        aplicarDiferenca(efeitosAntes, efeitosDepois);
        return toDTO(pedidoVendaRepository.save(pedido));
    }

    @Transactional
    public void excluir(Long id) {
        PedidoVenda pedido = buscarPedido(id);
        Map<Long, Integer> efeitoAtual = calcularEfeito(pedido);
        aplicarDiferenca(efeitoAtual, Map.of());
        pedidoVendaRepository.delete(pedido);
    }


    private PedidoVenda buscarPedido(Long id) {
        return pedidoVendaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido de venda não encontrado."));
    }

    private Residuo buscarResiduo(Long id) {
        return residuoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resíduo não encontrado."));
    }

    private Pessoa buscarPessoa(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada."));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private void atualizarDados(PedidoVenda pedido, PedidoVendaRequestDTO dto) {
        Long pessoaAtualId = pedido.getPessoa() == null ? null : pedido.getPessoa().getId();
        Long usuarioAtualId = pedido.getUsuario() == null ? null : pedido.getUsuario().getId();

        Set<Long> residuosAtuais = pedido.getItens().stream()
                .map(item -> item.getResiduo().getId())
                .collect(Collectors.toSet());

        Pessoa pessoa = buscarPessoa(dto.pessoaId());
        if (!pessoa.getId().equals(pessoaAtualId)) {
            pessoa.exigirAtivo();
            pedido.setPessoa(pessoa);
        }

        Usuario usuario = buscarUsuario(dto.usuarioId());
        if (!usuario.getId().equals(usuarioAtualId)) {
            usuario.exigirAtivo();
            pedido.setUsuario(usuario);
        }

        List<PedidoVendaItem> itens = dto.itens().stream()
                .map(item -> criarItem(item, residuosAtuais))
                .toList();
        pedido.substituirItens(itens);

        BigDecimal total = BigDecimal.ZERO;
        for (PedidoVendaItem item : itens) {
            total = total.add(item.getSubtotal());
        }
        pedido.setValorTotal(total);
    }

    private void aplicarDiferenca(Map<Long, Integer> efeitoAntes, Map<Long, Integer> efeitoDepois) {
        Set<Long> chaves = new HashSet<>();
        chaves.addAll(efeitoAntes.keySet());
        chaves.addAll(efeitoDepois.keySet());

        int diferenca;
        for (Long chave : chaves) {
            diferenca = efeitoDepois.getOrDefault(chave, 0) - efeitoAntes.getOrDefault(chave, 0);

            if (diferenca > 0) buscarResiduo(chave).removerEstoque(diferenca);
            if (diferenca < 0) buscarResiduo(chave).adicionarEstoque(Math.abs(diferenca));
        }
    }

    private Map<Long, Integer> calcularEfeito(PedidoVenda pedido) {
        Map<Long, Integer> dict = new HashMap<>();

        if (!pedido.getStatus().equals(Status.ENTREGUE)) return dict;

        for (PedidoVendaItem item : pedido.getItens()) {
            dict.merge(item.getResiduo().getId(), item.getQuantidade(), Integer::sum);
        }

        return dict;
    }

    private PedidoVendaItem criarItem(PedidoVendaItemRequestDTO dto, Set<Long> residuos) {
        PedidoVendaItem item = new PedidoVendaItem();
        item.setSubtotal(dto.precoUnitario().multiply(BigDecimal.valueOf(dto.quantidade())));
        item.setQuantidade(dto.quantidade());
        Residuo residuo = buscarResiduo(dto.residuoId());
        if (!residuos.contains(dto.residuoId())) {
            residuo.exigirAtivo();
        }
        item.setResiduo(residuo);
        item.setPrecoUnitario(dto.precoUnitario());
        return item;
    }

    private PedidoVendaResponseDTO toDTO(PedidoVenda pedido) {
        List<PedidoVendaItemResponseDTO> itens = pedido.getItens().stream()
                .map(item -> new PedidoVendaItemResponseDTO(
                        item.getId(),
                        item.getResiduo().getId(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()
                ))
                .toList();

        return new PedidoVendaResponseDTO(
                pedido.getId(),
                pedido.getPessoa().getId(),
                pedido.getUsuario().getId(),
                pedido.getDataCriacao(),
                pedido.getStatus(),
                itens,
                pedido.getValorTotal()
        );
    }
}