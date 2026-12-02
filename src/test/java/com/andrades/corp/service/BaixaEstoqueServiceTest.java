package com.andrades.corp.service;

import com.andrades.corp.dto.BaixaEstoqueDTO.*;
import com.andrades.corp.entities.BaixaEstoque;
import com.andrades.corp.entities.Residuo;
import com.andrades.corp.entities.Usuario;
import com.andrades.corp.enums.Categoria;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.enums.Perfil;
import com.andrades.corp.repository.BaixaEstoqueRepository;
import com.andrades.corp.repository.ResiduoRepository;
import com.andrades.corp.repository.UsuarioRepository;
import com.andrades.corp.security.Autenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BaixaEstoqueServiceTest {

    private static final Long ADMIN_ID = 1L;
    private static final Long FUNCIONARIO_ID = 2L;
    private static final Long RESIDUO_ID = 10L;

    private BaixaEstoqueRepository baixaEstoqueRepository;
    private ResiduoRepository residuoRepository;
    private BaixaEstoqueService service;
    private Residuo residuo;
    private Usuario administrador;

    @BeforeEach
    void preparar() {
        baixaEstoqueRepository = mock(BaixaEstoqueRepository.class);
        residuoRepository = mock(ResiduoRepository.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        UsuarioService usuarioService = new UsuarioService(usuarioRepository, null, null);
        service = new BaixaEstoqueService(baixaEstoqueRepository, residuoRepository, usuarioService);

        administrador = new Usuario();
        administrador.setNome("Admin");
        administrador.alterarPerfil(Perfil.ADMINISTRADOR);

        Usuario funcionario = new Usuario();
        funcionario.setNome("Funcionário");

        residuo = new Residuo();
        residuo.setNome("Notebook");
        residuo.setCategoria(Categoria.COMPUTADORES_NOTEBOOKS);
        residuo.adicionarEstoque(10);

        when(usuarioRepository.findById(ADMIN_ID)).thenReturn(Optional.of(administrador));
        when(usuarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(funcionario));
        when(residuoRepository.findById(RESIDUO_ID)).thenReturn(Optional.of(residuo));
        when(baixaEstoqueRepository.save(any(BaixaEstoque.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    private Autenticado admin() {
        return new Autenticado(ADMIN_ID, Papel.ADMINISTRADOR);
    }

    @Test
    void baixaValidaReduzSaldoEGravaHistorico() {
        BaixaEstoqueResponseDTO resposta = service.baixar(RESIDUO_ID, new BaixaEstoqueRequestDTO(3, "  Enviado para reciclagem  "), admin());

        assertEquals(7, residuo.getQuantidade());

        ArgumentCaptor<BaixaEstoque> captor = ArgumentCaptor.forClass(BaixaEstoque.class);
        verify(baixaEstoqueRepository).save(captor.capture());
        BaixaEstoque baixa = captor.getValue();
        assertSame(residuo, baixa.getResiduo());
        assertSame(administrador, baixa.getRealizadaPor());
        assertEquals(3, baixa.getQuantidade());
        assertEquals("Enviado para reciclagem", baixa.getObservacao());
        assertNotNull(baixa.getDataHora());

        assertEquals(10, resposta.saldoAnterior());
        assertEquals(7, resposta.saldoPosterior());
        assertEquals("Notebook", resposta.residuoNome());
        assertEquals("Admin", resposta.usuarioNome());
    }

    @Test
    void baixaDeTodoOEstoqueZeraOSaldo() {
        service.baixar(RESIDUO_ID, new BaixaEstoqueRequestDTO(10, "Descarte"), admin());

        assertEquals(0, residuo.getQuantidade());
    }

    @Test
    void quantidadeMaiorQueEstoqueFalhaSemAlterarNada() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.baixar(RESIDUO_ID, new BaixaEstoqueRequestDTO(11, "Descarte"), admin()));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        assertEquals("Estoque insuficiente.", erro.getReason());
        assertEquals(10, residuo.getQuantidade());
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void quantidadeZeroFalha() {
        assertQuantidadeInvalida(0);
    }

    @Test
    void quantidadeNegativaFalha() {
        assertQuantidadeInvalida(-5);
    }

    private void assertQuantidadeInvalida(Integer quantidade) {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.baixar(RESIDUO_ID, new BaixaEstoqueRequestDTO(quantidade, "Descarte"), admin()));

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
        assertEquals(10, residuo.getQuantidade());
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void observacaoVaziaFalha() {
        assertObservacaoInvalida("");
    }

    @Test
    void observacaoSoComEspacosFalha() {
        assertObservacaoInvalida("    ");
    }

    @Test
    void observacaoNulaFalha() {
        assertObservacaoInvalida(null);
    }

    private void assertObservacaoInvalida(String observacao) {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.baixar(RESIDUO_ID, new BaixaEstoqueRequestDTO(3, observacao), admin()));

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
        assertEquals(10, residuo.getQuantidade());
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void usuarioNaoAdministradorERejeitado() {
        Autenticado funcionario = new Autenticado(FUNCIONARIO_ID, Papel.FUNCIONARIO);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.baixar(RESIDUO_ID, new BaixaEstoqueRequestDTO(3, "Descarte"), funcionario));

        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
        assertEquals(10, residuo.getQuantidade());
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void residuoInativoERejeitado() {
        residuo.inativar();

        assertThrows(RuntimeException.class,
                () -> service.baixar(RESIDUO_ID, new BaixaEstoqueRequestDTO(3, "Descarte"), admin()));

        assertEquals(10, residuo.getQuantidade());
        verify(baixaEstoqueRepository, never()).save(any());
    }
}
