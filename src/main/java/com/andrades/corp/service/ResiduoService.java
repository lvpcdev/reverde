package com.andrades.corp.service;

import com.andrades.corp.dto.ResiduoDTO.ResiduoRequestDTO;
import com.andrades.corp.dto.ResiduoDTO.ResiduoResponseDTO;
import com.andrades.corp.entities.Residuo;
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
        residuo.setQuantidade(dto.quantidade());
        Long codigoAntigo = residuoRepository.buscarUltimoCodigoDaCategoria(categoriaId);
        if (codigoAntigo == null) {
            residuo.setCodigo(categoriaId.longValue());
        } else {
            residuo.setCodigo(codigoAntigo + 5);
        }
        return toDTO(residuoRepository.save(residuo));
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponseDTO> listarPorCategoria(Integer categoriaId) {
        return residuoRepository.listarPorCategoria(categoriaId).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponseDTO> listarTodos() {
        return residuoRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public ResiduoResponseDTO buscarPorCodigo(Long codigo) {
        return toDTO(buscarResiduo(codigo));
    }

    @Transactional
    public ResiduoResponseDTO atualizar(Long codigo, ResiduoRequestDTO dto) {
        Residuo residuo = buscarResiduo(codigo);
        atualizarDados(residuo, dto);
        return toDTO(residuoRepository.save(residuo));
    }


    private void atualizarDados(Residuo residuo, ResiduoRequestDTO dto) {
        residuo.setNome(dto.nome());
    }

    private Residuo buscarResiduo(Long codigo) {
        return residuoRepository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resíduo não encontrado."));
    }

    private ResiduoResponseDTO toDTO(Residuo residuo) {
        return new ResiduoResponseDTO(
                residuo.getCodigo(),
                residuo.getNome(),
                residuo.getQuantidade()
        );
    }
}