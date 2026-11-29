package com.andrades.corp.service;

import com.andrades.corp.dto.PedidoColetaDTO.*;
import com.andrades.corp.entities.*;
import com.andrades.corp.entities.PedidoColeta.Status;
import com.andrades.corp.repository.*;
import com.andrades.corp.security.Autenticado;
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
    private final PontoColetaRepository pontoColetaRepository;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;

    public PedidoColetaService(PedidoColetaRepository pedidoColetaRepository, ResiduoRepository residuoRepository, PessoaRepository pessoaRepository, PontoColetaRepository pontoColetaRepository, ClienteService clienteService, UsuarioService usuarioService) {
        this.pedidoColetaRepository = pedidoColetaRepository;
        this.residuoRepository = residuoRepository;
        this.pessoaRepository = pessoaRepository;
        this.pontoColetaRepository = pontoColetaRepository;
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public PedidoColetaResponseDTO criar(PedidoColetaRequestDTO dto, Autenticado autenticado) {
        Usuario usuario = usuarioService.exigirUsuarioAtivo(autenticado);
        return registrar(dto, usuario);
    }

    @Transactional
    public PedidoColetaResponseDTO criarComoCliente(PedidoColetaClienteRequestDTO dto, Autenticado autenticado) {
        Pessoa pessoa = clienteService.exigirClienteAtivo(autenticado);
        PedidoColetaRequestDTO pedido = new PedidoColetaRequestDTO(
                pessoa.getId(), dto.dataDesejada(), Status.PENDENTE, dto.itens(), dto.pontoColetaId());
        return registrar(pedido, null);
    }

    @Transactional(readOnly = true)
    public List<PedidoColetaResponseDTO> listarDoCliente(Autenticado autenticado) {
        Pessoa pessoa = clienteService.exigirClienteAtivo(autenticado);
        return pedidoColetaRepository.findByPessoaId(pessoa.getId()).stream().map(this::toDTO).toList();
    }

    private PedidoColetaResponseDTO registrar(PedidoColetaRequestDTO dto, Usuario usuario) {
        PedidoColeta pedido = new PedidoColeta();
        pedido.setDataDesejada(dto.dataDesejada());

        Pessoa pessoa = buscarPessoa(dto.pessoaId());
        pessoa.exigirAtivo();
        pedido.setPessoa(pessoa);

        pedido.setUsuario(usuario);

        PontoColeta pontoColeta = buscarPontoColeta(dto.pontoColetaId());
        pontoColeta.exigirAtivo();
        pedido.setPontoColeta(pontoColeta);

        List<PedidoColetaItem> itens = dto.itens().stream().map(this::criarItem).toList();
        pedido.substituirItens(itens);

        pedido.setStatus(Status.PENDENTE);
        return toDTO(pedidoColetaRepository.save(pedido));
    }

    private PedidoColetaItem criarItem(PedidoColetaItemRequestDTO dto) {
        PedidoColetaItem item = new PedidoColetaItem();
        item.setDescricao(dto.descricao());
        item.setQuantidade(dto.quantidade());
        return item;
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
    public PedidoColetaResponseDTO atualizar(Long id, PedidoColetaAtualizacaoRequestDTO dto, Autenticado autenticado) {
        Usuario usuario = usuarioService.exigirUsuarioAtivo(autenticado);
        PedidoColeta pedido = buscarPedido(id);
        Status statusAtual = pedido.getStatus();

        if (dto.status() == Status.CONCLUIDO && statusAtual != Status.CONCLUIDO)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Para concluir o pedido, vincule os resíduos pela conclusão.");

        if (!statusAtual.podeIrPara(dto.status()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, String.format("Não é possível mudar o status de %s para %s.", statusAtual, dto.status()));

        Map<Long, Integer> efeitoAntes = calcularEfeito(pedido);

        pedido.setDataDesejada(dto.dataDesejada());

        PontoColeta pontoColeta = buscarPontoColeta(dto.pontoColetaId());
        if (!pontoColeta.getId().equals(pedido.getPontoColeta().getId())) {
            pontoColeta.exigirAtivo();
            pedido.setPontoColeta(pontoColeta);
        }

        if (pedido.getUsuario() == null) {
            pedido.setUsuario(usuario);
        }

        pedido.setStatus(dto.status());

        Map<Long, Integer> efeitoDepois = calcularEfeito(pedido);
        aplicarDiferenca(efeitoAntes, efeitoDepois);
        return toDTO(pedidoColetaRepository.save(pedido));
    }

    @Transactional
    public PedidoColetaResponseDTO concluir(Long id, ConcluirPedidoColetaRequestDTO dto, Autenticado autenticado) {
        PedidoColeta pedido = buscarPedido(id);

        if (pedido.getStatus() == Status.CONCLUIDO || pedido.getStatus() == Status.CANCELADO)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O pedido já foi finalizado.");

        Usuario usuario = usuarioService.exigirUsuarioAtivo(autenticado);

        Map<Long, Long> vinculos = new HashMap<>();
        for (VinculoItemRequestDTO vinculo : dto.vinculos()) {
            if (vinculos.containsKey(vinculo.itemId()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O item " + vinculo.itemId() + " foi informado mais de uma vez.");
            vinculos.put(vinculo.itemId(), vinculo.residuoId());
        }

        Set<Long> idsItens = new HashSet<>();
        for (PedidoColetaItem item : pedido.getItens()) {
            idsItens.add(item.getId());
        }
        if (!idsItens.equals(vinculos.keySet()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Os vínculos devem cobrir exatamente os itens do pedido.");

        for (PedidoColetaItem item : pedido.getItens()) {
            Residuo residuo = buscarResiduo(vinculos.get(item.getId()));
            residuo.exigirAtivo();
            item.setResiduo(residuo);
        }

        Map<Long, Integer> efeitoAntes = calcularEfeito(pedido);
        pedido.setUsuario(usuario);
        pedido.setStatus(Status.CONCLUIDO);
        Map<Long, Integer> efeitoDepois = calcularEfeito(pedido); // agora conta os itens vinculados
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada."));
    }

    private PontoColeta buscarPontoColeta(Long id) {
        return pontoColetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ponto de coleta não encontrado."));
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
            if (item.getResiduo() == null) continue;
            dict.merge(item.getResiduo().getId(), item.getQuantidade(), Integer::sum);
        }

        return dict;
    }

    private PedidoColetaResponseDTO toDTO(PedidoColeta pedido) {
        List<PedidoColetaItemResponseDTO> itens = pedido.getItens().stream()
                .map(item -> new PedidoColetaItemResponseDTO(
                        item.getId(),
                        item.getDescricao(),
                        item.getResiduo() == null ? null : item.getResiduo().getId(),
                        item.getQuantidade()
                ))
                .toList();

        return new PedidoColetaResponseDTO(
                pedido.getId(),
                pedido.getPessoa().getId(),
                pedido.getUsuario() == null ? null : pedido.getUsuario().getId(),
                pedido.getDataDesejada(),
                pedido.getStatus(),
                itens,
                pedido.getPontoColeta().getId()
        );
    }
}
