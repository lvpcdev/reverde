package com.andrades.corp.service;

import com.andrades.corp.dto.ResiduoDTO.ResiduoRequestDTO;
import com.andrades.corp.dto.ResiduoDTO.ResiduoResponseDTO;
import com.andrades.corp.entities.Residuo;
import com.andrades.corp.enums.Situacao;
import com.andrades.corp.repository.ResiduoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ResiduoService {

    private final ResiduoRepository residuoRepository;

    public ResiduoService(ResiduoRepository residuoRepository) {
        this.residuoRepository = residuoRepository;
    }

    @Transactional
    public ResiduoResponseDTO criar(ResiduoRequestDTO dto, Integer categoriaId) {
        Residuo residuo = new Residuo();
        residuo.setNome(dto.nome());
        Long idAntigo = residuoRepository.buscarUltimoIdDaCategoria(categoriaId);
        if (idAntigo == null) {
            residuo.setId(categoriaId.longValue());
        } else {
            residuo.setId(idAntigo + 5);
        }
        return toDTO(residuoRepository.save(residuo));
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponseDTO> listarPorCategoria(Integer categoriaId) {
        return residuoRepository.listarPorCategoria(categoriaId).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponseDTO> listarTodos() {
        return residuoRepository.findBySituacao(Situacao.ATIVO).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResiduoResponseDTO buscarPorId(Long id) {
        return toDTO(buscarResiduo(id));
    }

    @Transactional
    public ResiduoResponseDTO atualizar(Long id, ResiduoRequestDTO dto) {
        Residuo residuo = buscarResiduo(id);
        atualizarDados(residuo, dto);
        return toDTO(residuoRepository.save(residuo));
    }

    @Transactional
    public void inativar(Long id) {
        Residuo residuo = buscarResiduo(id);
        residuo.inativar();
        residuoRepository.save(residuo);
    }

    @Transactional
    public void reativar(Long id) {
        Residuo residuo = buscarResiduo(id);
        residuo.reativar();
        residuoRepository.save(residuo);
    }


    private void atualizarDados(Residuo residuo, ResiduoRequestDTO dto) {
        if (!residuo.estaAtivo()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Só é possível alterar resíduos ativos.");
        residuo.setNome(dto.nome());
    }

    private Residuo buscarResiduo(Long id) {
        return residuoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resíduo não encontrado."));
    }

    private ResiduoResponseDTO toDTO(Residuo residuo) {
        return new ResiduoResponseDTO(
                residuo.getId(),
                residuo.getNome(),
                residuo.getQuantidade()
        );
    }
}