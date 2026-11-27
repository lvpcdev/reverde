package com.andrades.corp.service;

import com.andrades.corp.dto.PontoColetaDTO.*;
import com.andrades.corp.entities.PontoColeta;
import com.andrades.corp.repository.PontoColetaRepository;
import com.andrades.corp.utils.ArvoreAVL;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PontoColetaService {
    private final PontoColetaRepository pontoColetaRepository;
    private ArvoreAVL<PontoColeta> arvore = new ArvoreAVL<>();

    public PontoColetaService(PontoColetaRepository pontoColetaRepository) {
        this.pontoColetaRepository = pontoColetaRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void carregarArvore() {
        ArvoreAVL<PontoColeta> novaArvore = new ArvoreAVL<>();
        List<PontoColeta> pontos = pontoColetaRepository.findAll();
        for (PontoColeta ponto : pontos) {
            novaArvore.inserir(ponto);
        }
        this.arvore = novaArvore;
    }

    @Transactional
    public PontoColetaResponseDTO criar(PontoColetaRequestDTO dto) {

        String nome = normalizarNome(dto.nome());

        pontoColetaRepository.findByNomeIgnoreCase(nome).ifPresent(existente -> {
            String mensagem = existente.estaAtivo()
                    ? "Já existe um ponto de coleta com este nome."
                    : "Já existe um ponto de coleta com este nome, mas o ponto está inativo. Reative-o.";
            throw new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
        });
        PontoColeta pontoColeta = new PontoColeta();
        pontoColeta.setNome(nome);
        pontoColeta.setEndereco(dto.endereco());

        PontoColeta pontoColetaInserido = pontoColetaRepository.save(pontoColeta);
        synchronized (this) {
            arvore.inserir(pontoColetaInserido);
        }
        return toDTO(pontoColetaInserido);
    }

    @Transactional
    public PontoColetaResponseDTO atualizar(PontoColetaRequestDTO dto, Long id) {

        String nome = normalizarNome(dto.nome());
        PontoColeta pontoColeta = buscarPontoColeta(id);
        if (pontoColetaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um Ponto de Coleta com este Nome.");
        }
        atualizarDados(pontoColeta, dto, nome);

        PontoColeta pontoColetaAtualizado = pontoColetaRepository.save(pontoColeta);
        carregarArvore();

        return toDTO(pontoColetaAtualizado);
    }


    @Transactional(readOnly = true)
    public PontoColetaResponseDTO buscarPorId(Long id) {
        return toDTO(buscarPontoColeta(id));
    }

    public PontoColetaResponseDTO buscarPorNome(String nome) {
        String nomeNormalizado = normalizarNome(nome);
        PontoColeta pontoColeta = new PontoColeta();
        pontoColeta.setNome(nomeNormalizado);

        synchronized (this) {
            return toDTO(arvore.buscar(pontoColeta));
        }
    }

    public synchronized List<PontoColetaResponseDTO> listarTodos() {
        return arvore.emOrdem(ponto -> ponto.estaAtivo()).stream().map(this::toDTO).toList();
    }

    public synchronized List<PontoColetaResponseDTO> listarInativos() {
        return arvore.emOrdem(ponto -> !ponto.estaAtivo()).stream().map(this::toDTO).toList();
    }

    @Transactional
    public void inativar(Long id) {
        PontoColeta pontoColeta = buscarPontoColeta(id);
        pontoColeta.inativar();
        pontoColetaRepository.save(pontoColeta);
        carregarArvore();
    }

    @Transactional
    public void reativar(Long id) {
        PontoColeta pontoColeta = buscarPontoColeta(id);
        pontoColeta.reativar();
        pontoColetaRepository.save(pontoColeta);
        carregarArvore();
    }


    private void atualizarDados(PontoColeta pontoColeta, PontoColetaRequestDTO dto, String nome) {
        if (!pontoColeta.estaAtivo()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Só é possível alterar pontos de coleta ativos.");
        pontoColeta.setNome(nome);
        pontoColeta.setEndereco(dto.endereco());
    }

    private PontoColeta buscarPontoColeta(Long id) {
        return pontoColetaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ponto de Coleta não encontrado."));
    }

    private String normalizarNome(String nome) {
        return nome.trim();
    }

    private PontoColetaResponseDTO toDTO(PontoColeta pontoColeta) {
        return new PontoColetaResponseDTO(
                pontoColeta.getId(),
                pontoColeta.getNome(),
                pontoColeta.getEndereco(),
                pontoColeta.getSituacao()
        );
    }
}
