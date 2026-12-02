package com.andrades.corp.service;

import com.andrades.corp.dto.BaixaEstoqueDTO.*;
import com.andrades.corp.entities.BaixaEstoque;
import com.andrades.corp.entities.Residuo;
import com.andrades.corp.entities.Usuario;
import com.andrades.corp.enums.Perfil;
import com.andrades.corp.enums.StatusBaixa;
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
    private final BaixaEstoqueRepository baixaEstoqueRepository;
    private final ResiduoRepository residuoRepository;
    private final UsuarioService usuarioService;

    public BaixaEstoqueService(BaixaEstoqueRepository baixaEstoqueRepository, ResiduoRepository residuoRepository, UsuarioService usuarioService) {
        this.baixaEstoqueRepository = baixaEstoqueRepository;
        this.residuoRepository = residuoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public BaixaEstoqueResponseDTO solicitar(Long residuoId, BaixaEstoqueRequestDTO dto, Autenticado autenticado) {
        Usuario usuario = usuarioService.exigirUsuarioAtivo(autenticado);

        Residuo residuo = buscarResiduo(residuoId);
        residuo.exigirAtivo();

        BaixaEstoque baixa = new BaixaEstoque();
        baixa.setResiduo(residuo);
        baixa.setQuantidade(dto.quantidade());
        baixa.setObservacao(dto.observacao());
        baixa.setCriadaPor(usuario);
        baixa.setDataCriacao(LocalDateTime.now());
        baixa.conferirEstoque();

        return toDTO(baixaEstoqueRepository.save(baixa));
    }

    @Transactional
    public BaixaEstoqueResponseDTO editar(Long id, BaixaEstoqueRequestDTO dto, Autenticado autenticado) {
        Usuario usuario = usuarioService.exigirUsuarioAtivo(autenticado);

        BaixaEstoque baixa = buscarBaixa(id);
        if (usuario.getPerfil() != Perfil.ADMINISTRADOR && !baixa.getCriadaPor().getId().equals(usuario.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você só pode editar as baixas que solicitou.");

        baixa.editar(dto.quantidade(), dto.observacao(), usuario, LocalDateTime.now());
        return toDTO(baixaEstoqueRepository.save(baixa));
    }

    @Transactional
    public BaixaEstoqueResponseDTO aprovar(Long id, Autenticado autenticado) {
        Usuario administrador = usuarioService.exigirAdministrador(autenticado);
        BaixaEstoque baixa = buscarBaixa(id);
        baixa.aprovar(administrador, LocalDateTime.now());
        return toDTO(baixaEstoqueRepository.save(baixa));
    }

    @Transactional
    public BaixaEstoqueResponseDTO cancelar(Long id, Autenticado autenticado) {
        Usuario administrador = usuarioService.exigirAdministrador(autenticado);
        BaixaEstoque baixa = buscarBaixa(id);
        baixa.cancelar(administrador, LocalDateTime.now());
        return toDTO(baixaEstoqueRepository.save(baixa));
    }

    @Transactional
    public void remover(Long id, Autenticado autenticado) {
        usuarioService.exigirAdministrador(autenticado);
        BaixaEstoque baixa = buscarBaixa(id);
        baixa.exigirRemovivel();
        baixaEstoqueRepository.delete(baixa);
    }

    @Transactional(readOnly = true)
    public List<BaixaEstoqueResponseDTO> listar(Long residuoId, StatusBaixa status, Autenticado autenticado) {
        usuarioService.exigirUsuarioAtivo(autenticado);

        List<BaixaEstoque> baixas;
        if (residuoId != null && status != null)
            baixas = baixaEstoqueRepository.findByResiduoIdAndStatusOrderByDataCriacaoDescIdDesc(residuoId, status);
        else if (residuoId != null)
            baixas = baixaEstoqueRepository.findByResiduoIdOrderByDataCriacaoDescIdDesc(residuoId);
        else if (status != null)
            baixas = baixaEstoqueRepository.findByStatusOrderByDataCriacaoDescIdDesc(status);
        else
            baixas = baixaEstoqueRepository.findAllByOrderByDataCriacaoDescIdDesc();

        return baixas.stream().map(this::toDTO).toList();
    }

    private BaixaEstoque buscarBaixa(Long id) {
        return baixaEstoqueRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Baixa de estoque não encontrada."));
    }

    private Residuo buscarResiduo(Long id) {
        return residuoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resíduo não encontrado."));
    }

    private BaixaEstoqueResponseDTO toDTO(BaixaEstoque baixa) {
        return new BaixaEstoqueResponseDTO(
                baixa.getId(),
                baixa.getResiduo().getId(),
                baixa.getQuantidade(),
                baixa.getObservacao(),
                baixa.getStatus(),
                baixa.getCriadaPor().getId(),
                baixa.getDataCriacao()
        );
    }
}
