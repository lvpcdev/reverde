package com.andrades.corp.service;

import com.andrades.corp.dto.ClienteDTO.*;
import com.andrades.corp.dto.PedidoColetaDTO.*;
import com.andrades.corp.entities.*;
import com.andrades.corp.entities.PedidoColeta.Status;
import com.andrades.corp.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PedidoColetaService {

    private final PedidoColetaRepository pedidoColetaRepository;
    private final ResiduoRepository residuoRepository;
    private final PessoaRepository pessoaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PontoColetaRepository pontoColetaRepository;
    private final ClienteService clienteService;

    public PedidoColetaService(PedidoColetaRepository pedidoColetaRepository, ResiduoRepository residuoRepository, PessoaRepository pessoaRepository, UsuarioRepository usuarioRepository, PontoColetaRepository pontoColetaRepository, ClienteService clienteService) {
        this.pedidoColetaRepository = pedidoColetaRepository;
        this.residuoRepository = residuoRepository;
        this.pessoaRepository = pessoaRepository;
        this.usuarioRepository = usuarioRepository;
        this.pontoColetaRepository = pontoColetaRepository;
        this.clienteService = clienteService;
    }

    @Transactional
    public PedidoColetaResponseDTO criar(PedidoColetaRequestDTO dto) {
        if (dto.usuarioId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O usuário é obrigatório.");
        return registrar(dto);
    }

    @Transactional
    public PedidoColetaResponseDTO criarComoCliente(PedidoColetaClienteRequestDTO dto) {
        Pessoa pessoa = clienteService.autenticar(dto.autorizacao().documento(), dto.autorizacao().senha());

        PedidoColetaRequestDTO pedido = new PedidoColetaRequestDTO(
                pessoa.getId(),
                null,
                dto.dataDesejada(),
                Status.PENDENTE,
                dto.itens(),
                dto.pontoColetaId()
        );
        return registrar(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoColetaResponseDTO> listarDoCliente(LoginClienteRequestDTO dto) {
        Pessoa pessoa = clienteService.autenticar(dto.documento(), dto.senha());
        return pedidoColetaRepository.findByPessoaId(pessoa.getId()).stream().map(this::toDTO).toList();
    }

    private PedidoColetaResponseDTO registrar(PedidoColetaRequestDTO dto) {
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada."));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private PontoColeta buscarPontoColeta(Long id) {
        return pontoColetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ponto de coleta não encontrado."));
    }

    private void atualizarDados(PedidoColeta pedido, PedidoColetaRequestDTO dto) {
        pedido.setDataDesejada(dto.dataDesejada());

        Long pessoaAtualId = pedido.getPessoa() == null ? null : pedido.getPessoa().getId();
        Long usuarioAtualId = pedido.getUsuario() == null ? null : pedido.getUsuario().getId();
        Long pontoColetaAtualId = pedido.getPontoColeta() == null ? null : pedido.getPontoColeta().getId();

        Set<Long> residuosAtuais = pedido.getItens().stream()
                .map(item -> item.getResiduo().getId())
                .collect(Collectors.toSet());

        Pessoa pessoa = buscarPessoa(dto.pessoaId());
        if (!pessoa.getId().equals(pessoaAtualId)) {
            pessoa.exigirAtivo();
            pedido.setPessoa(pessoa);
        }
        if (dto.usuarioId() != null) {
            Usuario usuario = buscarUsuario(dto.usuarioId());
            if (!usuario.getId().equals(usuarioAtualId)) {
                usuario.exigirAtivo();
                pedido.setUsuario(usuario);
            }
        }

        PontoColeta pontoColeta = buscarPontoColeta(dto.pontoColetaId());
        if (!pontoColeta.getId().equals(pontoColetaAtualId)) {
            pontoColeta.exigirAtivo();
            pedido.setPontoColeta(pontoColeta);
        }

        List<PedidoColetaItem> itens = dto.itens().stream()
                .map(item -> criarItem(item, residuosAtuais))
                .toList();
        pedido.substituirItens(itens);
    }

    private PedidoColetaItem criarItem(PedidoColetaItemRequestDTO dto, Set<Long> residuos) {
        PedidoColetaItem item = new PedidoColetaItem();
        Residuo residuo = buscarResiduo(dto.residuoId());
        if (!residuos.contains(dto.residuoId())) {
            residuo.exigirAtivo();
        }
        item.setResiduo(residuo);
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
                pedido.getUsuario() == null ? null : pedido.getUsuario().getId(),
                pedido.getDataDesejada(),
                pedido.getStatus(),
                itens,
                pedido.getPontoColeta().getId()
        );
    }
}
