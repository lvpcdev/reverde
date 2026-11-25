package com.andrades.corp.service;

import com.andrades.corp.dto.PontoColetaDTO.*;
import com.andrades.corp.entities.PontoColeta;
import com.andrades.corp.repository.PontoColetaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PontoColetaService {
    private final PontoColetaRepository pontoColetaRepository;

    public PontoColetaService(PontoColetaRepository pontoColetaRepository){
        this.pontoColetaRepository = pontoColetaRepository;
    }

    @Transactional
    public PontoColetaResponseDTO criar(PontoColetaRequestDTO dto){

        if(pontoColetaRepository.existsByNome(dto.nome())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já Existe um ponto com esse nome.");
        }
        PontoColeta pontoColeta = new PontoColeta();
        pontoColeta.setNome(dto.nome());
        pontoColeta.setEndereco(dto.endereco());

        return toDTO(pontoColetaRepository.save(pontoColeta));
    }

    @Transactional
    public PontoColetaResponseDTO atualizar(PontoColetaRequestDTO dto, Long id){
        PontoColeta pontoColeta = buscarPontoColeta(id);
        if(pontoColetaRepository.existsByNameAndIdNot(dto.nome(), id)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um Ponto de Coleta com este Nome.");
        }
        atualizarDados(pontoColeta, dto);
        return toDTO(pontoColetaRepository.save(pontoColeta));
    }


    @Transactional(readOnly = true)
    public PontoColetaResponseDTO buscarPorId(Long id){
        return toDTO(buscarPontoColeta(id));
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponseDTO> listarTodos(){
        return pontoColetaRepository.findAll().stream().map(this::toDTO).toList();
    }

    private void atualizarDados(PontoColeta pontoColeta, PontoColetaRequestDTO dto){
        pontoColeta.setNome(dto.nome());
        pontoColeta.setEndereco(dto.endereco());
    }

    private PontoColeta buscarPontoColeta(Long id){
        return pontoColetaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ponto de Coleta não encontrado."));
    }

    private PontoColetaResponseDTO toDTO(PontoColeta pontoColeta){
        return new PontoColetaResponseDTO(
                pontoColeta.getId(),
                pontoColeta.getNome(),
                pontoColeta.getEndereco()
        );
    }
}
