package com.andrades.corp.service;

import com.andrades.corp.dto.ResiduoDTO.ResiduoRequestDTO;
import com.andrades.corp.dto.ResiduoDTO.ResiduoResponseDTO;
import com.andrades.corp.entities.Residuo;
import com.andrades.corp.repository.ResiduoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResiduoService {

    private final ResiduoRepository residuoRepository;

    public ResiduoService(ResiduoRepository residuoRepository) {
        this.residuoRepository = residuoRepository;
    }

    public ResiduoResponseDTO cadastrarResiduo(ResiduoRequestDTO dto, Integer categoriaId) {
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

    public List<ResiduoResponseDTO> listarPorCategoria(Integer categoriaId) {
        return residuoRepository.listarPorCategoria(categoriaId).stream().map(this::toDTO).toList();
    }


    private ResiduoResponseDTO toDTO(Residuo residuo) {
        return new ResiduoResponseDTO(
                residuo.getCodigo(),
                residuo.getNome(),
                residuo.getQuantidade()
        );
    }


}
