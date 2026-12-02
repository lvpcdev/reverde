package com.andrades.corp.service;

import com.andrades.corp.dto.BaixaEstoqueDTO.*;
import com.andrades.corp.entities.BaixaEstoque;
import com.andrades.corp.entities.Residuo;
import com.andrades.corp.entities.Usuario;
import com.andrades.corp.repository.BaixaEstoqueRepository;
import com.andrades.corp.repository.ResiduoRepository;
import com.andrades.corp.security.Autenticado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BaixaEstoqueService {
    private static final int OBSERVACAO_MAXIMO = 255;

    private final BaixaEstoqueRepository baixaEstoqueRepository;
    private final ResiduoRepository residuoRepository;
    private final UsuarioService usuarioService;

    public BaixaEstoqueService(BaixaEstoqueRepository baixaEstoqueRepository, ResiduoRepository residuoRepository, UsuarioService usuarioService) {
        this.baixaEstoqueRepository = baixaEstoqueRepository;
        this.residuoRepository = residuoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public BaixaEstoqueResponseDTO baixar(Long residuoId, BaixaEstoqueRequestDTO dto, Autenticado autenticado) {
        Usuario usuario = usuarioService.exigirAdministrador(autenticado);

        Integer quantidade = dto.quantidade();
        if (quantidade == null || quantidade <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade deve ser maior que zero.");

        String observacao = normalizarObservacao(dto.observacao());

        Residuo residuo = buscarResiduo(residuoId);
        residuo.exigirAtivo();

        Integer saldoAnterior = residuo.getQuantidade();
        if (quantidade > saldoAnterior)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente.");

        residuo.removerEstoque(quantidade);

        BaixaEstoque baixa = new BaixaEstoque(residuo, quantidade, observacao, usuario, LocalDateTime.now(), saldoAnterior, residuo.getQuantidade());
        return toDTO(baixaEstoqueRepository.save(baixa));
    }

    @Transactional(readOnly = true)
    public List<BaixaEstoqueResponseDTO> listar(Long residuoId, Autenticado autenticado) {
        usuarioService.exigirAdministrador(autenticado);

        List<BaixaEstoque> baixas = residuoId == null
                ? baixaEstoqueRepository.findAllByOrderByDataHoraDescIdDesc()
                : baixaEstoqueRepository.findByResiduoIdOrderByDataHoraDescIdDesc(residuoId);

        return baixas.stream().map(this::toDTO).toList();
    }

    private String normalizarObservacao(String observacao) {
        String texto = observacao == null ? "" : observacao.trim();

        if (texto.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A observação é obrigatória.");

        if (texto.length() > OBSERVACAO_MAXIMO)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A observação deve ter no máximo 255 caracteres.");

        return texto;
    }

    private Residuo buscarResiduo(Long id) {
        return residuoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resíduo não encontrado."));
    }

    private BaixaEstoqueResponseDTO toDTO(BaixaEstoque baixa) {
        return new BaixaEstoqueResponseDTO(
                baixa.getId(),
                baixa.getResiduo().getId(),
                baixa.getResiduo().getNome(),
                baixa.getQuantidade(),
                baixa.getObservacao(),
                baixa.getRealizadaPor().getId(),
                baixa.getRealizadaPor().getNome(),
                baixa.getDataHora(),
                baixa.getSaldoAnterior(),
                baixa.getSaldoPosterior()
        );
    }
}
