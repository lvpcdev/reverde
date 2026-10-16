package com.andrades.corp.controller;


import com.andrades.corp.dto.FornecedorDTO.*;
import com.andrades.corp.service.FornecedorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/fornecedor")
public class FornecedorControler {
    private final FornecedorService fornecedorService;

    public FornecedorControler(FornecedorService fornecedorService){
        this.fornecedorService = fornecedorService;
    }

    @PostMapping
    public FornecedorResponseDTO cadastrarFornecedor(@Valid @RequestBody FornecedorRequestDTO dto){
        return fornecedorService.cadastrarFornecedor(dto);
    }

    @PutMapping("/{codigo}")
    public FornecedorResponseDTO atualizarFornecedor(@Valid @RequestBody FornecedorRequestDTO dto, @PathVariable Long codigo){
        return fornecedorService.atualizarFornecedor(dto, codigo);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> removerFornecedor(@PathVariable Long codigo){
        fornecedorService.removerFornecedor(codigo);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{codigo}")
    public  FornecedorResponseDTO buscarFornecedorPorCodigo(@PathVariable Long codigo){
        return fornecedorService.buscarFornecedorPorCodigo(codigo);
    }

    @GetMapping()
    public List<FornecedorResponseDTO> listarFornecedores(){
        return fornecedorService.listarFornecedores();
    }
}
