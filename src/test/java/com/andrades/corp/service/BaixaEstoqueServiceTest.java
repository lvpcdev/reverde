package com.andrades.corp.service;

import com.andrades.corp.dto.BaixaEstoqueDTO.*;
import com.andrades.corp.entities.BaixaEstoque;
import com.andrades.corp.entities.Residuo;
import com.andrades.corp.entities.Usuario;
import com.andrades.corp.enums.Categoria;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.enums.Perfil;
import com.andrades.corp.enums.StatusBaixa;
import com.andrades.corp.exceptions.TransicaoInvalidaException;
import com.andrades.corp.repository.BaixaEstoqueRepository;
import com.andrades.corp.repository.ResiduoRepository;
import com.andrades.corp.repository.UsuarioRepository;
import com.andrades.corp.security.Autenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BaixaEstoqueServiceTest {

    private static final Long ADMIN_ID = 1L;
    private static final Long FUNCIONARIO_ID = 2L;
    private static final Long OUTRO_FUNCIONARIO_ID = 3L;
    private static final Long INATIVO_ID = 4L;
    private static final Long RESIDUO_ID = 10L;
    private static final Long BAIXA_ID = 100L;

    private BaixaEstoqueRepository baixaEstoqueRepository;
    private BaixaEstoqueService service;
    private Residuo residuo;
    private Usuario administrador;
    private Usuario funcionario;
    private Usuario outroFuncionario;

    @BeforeEach
    void preparar() {
        baixaEstoqueRepository = mock(BaixaEstoqueRepository.class);
        ResiduoRepository residuoRepository = mock(ResiduoRepository.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        UsuarioService usuarioService = new UsuarioService(usuarioRepository, null, null);
        service = new BaixaEstoqueService(baixaEstoqueRepository, residuoRepository, usuarioService);

        administrador = usuario(ADMIN_ID, "Admin");
        administrador.alterarPerfil(Perfil.ADMINISTRADOR);
        funcionario = usuario(FUNCIONARIO_ID, "Funcionário");
        outroFuncionario = usuario(OUTRO_FUNCIONARIO_ID, "Outro Funcionário");
        Usuario inativo = usuario(INATIVO_ID, "Inativo");
        inativo.inativar();

        residuo = new Residuo();
        ReflectionTestUtils.setField(residuo, "id", RESIDUO_ID);
        residuo.setNome("Notebook");
        residuo.setCategoria(Categoria.COMPUTADORES_NOTEBOOKS);
        residuo.adicionarEstoque(10);

        when(usuarioRepository.findById(ADMIN_ID)).thenReturn(Optional.of(administrador));
        when(usuarioRepository.findById(FUNCIONARIO_ID)).thenReturn(Optional.of(funcionario));
        when(usuarioRepository.findById(OUTRO_FUNCIONARIO_ID)).thenReturn(Optional.of(outroFuncionario));
        when(usuarioRepository.findById(INATIVO_ID)).thenReturn(Optional.of(inativo));
        when(residuoRepository.findById(RESIDUO_ID)).thenReturn(Optional.of(residuo));
        when(baixaEstoqueRepository.save(any(BaixaEstoque.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    private Usuario usuario(Long id, String nome) {
        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", id);
        usuario.setNome(nome);
        return usuario;
    }

    private Autenticado admin() {
        return new Autenticado(ADMIN_ID, Papel.ADMINISTRADOR);
    }

    private Autenticado func() {
        return new Autenticado(FUNCIONARIO_ID, Papel.FUNCIONARIO);
    }

    private Autenticado outroFunc() {
        return new Autenticado(OUTRO_FUNCIONARIO_ID, Papel.FUNCIONARIO);
    }

    private BaixaEstoque pendente(Usuario criador, int quantidade) {
        BaixaEstoque baixa = new BaixaEstoque();
        ReflectionTestUtils.setField(baixa, "id", BAIXA_ID);
        baixa.setResiduo(residuo);
        baixa.setQuantidade(quantidade);
        baixa.setObservacao("Descarte");
        baixa.setCriadaPor(criador);
        baixa.setDataCriacao(LocalDateTime.now());
        when(baixaEstoqueRepository.findById(BAIXA_ID)).thenReturn(Optional.of(baixa));
        return baixa;
    }

    private BaixaEstoque aprovada(int quantidade) {
        BaixaEstoque baixa = pendente(funcionario, quantidade);
        baixa.aprovar(administrador, LocalDateTime.now());
        return baixa;
    }

    private BaixaEstoqueRequestDTO pedido(Integer quantidade, String observacao) {
        return new BaixaEstoqueRequestDTO(quantidade, observacao);
    }

    private void assertStatus(HttpStatus esperado, Runnable acao) {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class, acao::run);
        assertEquals(esperado, erro.getStatusCode());
    }

    @Test
    void funcionarioSolicitaBaixaPendenteSemAlterarEstoque() {
        BaixaEstoqueResponseDTO resposta = service.solicitar(RESIDUO_ID, pedido(3, "  Enviado para reciclagem  "), func());

        assertEquals(StatusBaixa.PENDENTE, resposta.status());
        assertEquals(10, residuo.getQuantidade());
        assertEquals("Enviado para reciclagem", resposta.observacao());
        assertEquals(FUNCIONARIO_ID, resposta.criadaPorId());
        assertNotNull(resposta.dataCriacao());
        assertNull(resposta.saldoAnterior());
        assertNull(resposta.saldoPosterior());
        assertNull(resposta.aprovadaPorNome());
    }

    @Test
    void administradorSolicitaBaixaQueTambemNascePendente() {
        ArgumentCaptor<BaixaEstoque> captor = ArgumentCaptor.forClass(BaixaEstoque.class);

        service.solicitar(RESIDUO_ID, pedido(3, "Descarte"), admin());

        verify(baixaEstoqueRepository).save(captor.capture());
        assertEquals(StatusBaixa.PENDENTE, captor.getValue().getStatus());
        assertSame(administrador, captor.getValue().getCriadaPor());
        assertEquals(10, residuo.getQuantidade());
    }

    @Test
    void clienteNaoSolicita() {
        assertStatus(HttpStatus.FORBIDDEN, () -> service.solicitar(RESIDUO_ID, pedido(3, "Descarte"), new Autenticado(FUNCIONARIO_ID, Papel.CLIENTE)));
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void usuarioInativoNaoSolicita() {
        assertStatus(HttpStatus.UNAUTHORIZED, () -> service.solicitar(RESIDUO_ID, pedido(3, "Descarte"), new Autenticado(INATIVO_ID, Papel.FUNCIONARIO)));
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void solicitarMaisQueOEstoqueFalha() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.solicitar(RESIDUO_ID, pedido(11, "Descarte"), func()));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        assertEquals("Estoque insuficiente.", erro.getReason());
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void solicitarComQuantidadeZeroOuNegativaFalha() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.solicitar(RESIDUO_ID, pedido(0, "Descarte"), func()));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.solicitar(RESIDUO_ID, pedido(-5, "Descarte"), func()));
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void solicitarComObservacaoVaziaOuSoEspacosFalha() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.solicitar(RESIDUO_ID, pedido(3, ""), func()));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.solicitar(RESIDUO_ID, pedido(3, "    "), func()));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.solicitar(RESIDUO_ID, pedido(3, null), func()));
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void solicitarComResiduoInativoFalha() {
        residuo.inativar();

        assertThrows(TransicaoInvalidaException.class, () -> service.solicitar(RESIDUO_ID, pedido(3, "Descarte"), func()));
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void funcionarioEditaAPropriaPendente() {
        BaixaEstoque baixa = pendente(funcionario, 3);

        BaixaEstoqueResponseDTO resposta = service.editar(BAIXA_ID, pedido(5, " Nova observação "), func());

        assertEquals(5, baixa.getQuantidade());
        assertEquals("Nova observação", baixa.getObservacao());
        assertSame(funcionario, baixa.getEditadaPor());
        assertNotNull(baixa.getDataEdicao());
        assertEquals("Funcionário", resposta.editadaPorNome());
        assertEquals(StatusBaixa.PENDENTE, baixa.getStatus());
        assertEquals(10, residuo.getQuantidade());
    }

    @Test
    void funcionarioNaoEditaAPendenteDeOutro() {
        BaixaEstoque baixa = pendente(outroFuncionario, 3);

        assertStatus(HttpStatus.FORBIDDEN, () -> service.editar(BAIXA_ID, pedido(5, "Outra"), func()));
        assertEquals(3, baixa.getQuantidade());
        assertNull(baixa.getEditadaPor());
    }

    @Test
    void administradorEditaQualquerPendente() {
        BaixaEstoque baixa = pendente(funcionario, 3);

        service.editar(BAIXA_ID, pedido(4, "Ajuste do administrador"), admin());

        assertEquals(4, baixa.getQuantidade());
        assertSame(administrador, baixa.getEditadaPor());
    }

    @Test
    void editarComQuantidadeMaiorQueOEstoqueFalha() {
        BaixaEstoque baixa = pendente(funcionario, 3);

        assertStatus(HttpStatus.CONFLICT, () -> service.editar(BAIXA_ID, pedido(11, "Descarte"), func()));
        assertNull(baixa.getEditadaPor());
    }

    @Test
    void editarAprovadaFalha() {
        aprovada(3);

        assertThrows(TransicaoInvalidaException.class, () -> service.editar(BAIXA_ID, pedido(2, "Descarte"), admin()));
    }

    @Test
    void editarCanceladaFalha() {
        BaixaEstoque baixa = aprovada(3);
        baixa.cancelar(administrador, LocalDateTime.now());

        assertThrows(TransicaoInvalidaException.class, () -> service.editar(BAIXA_ID, pedido(2, "Descarte"), admin()));
    }

    @Test
    void aprovarReduzEstoqueEPreencheSaldos() {
        BaixaEstoque baixa = pendente(funcionario, 3);

        BaixaEstoqueResponseDTO resposta = service.aprovar(BAIXA_ID, admin());

        assertEquals(7, residuo.getQuantidade());
        assertEquals(StatusBaixa.APROVADO, baixa.getStatus());
        assertEquals(10, resposta.saldoAnterior());
        assertEquals(7, resposta.saldoPosterior());
        assertSame(administrador, baixa.getAprovadaPor());
        assertNotNull(baixa.getDataAprovacao());
        assertEquals("Admin", resposta.aprovadaPorNome());
    }

    @Test
    void funcionarioNaoAprova() {
        BaixaEstoque baixa = pendente(funcionario, 3);

        assertStatus(HttpStatus.FORBIDDEN, () -> service.aprovar(BAIXA_ID, func()));
        assertEquals(StatusBaixa.PENDENTE, baixa.getStatus());
        assertEquals(10, residuo.getQuantidade());
    }

    @Test
    void aprovarComEstoqueInsuficienteFalhaSemAlterarNada() {
        BaixaEstoque baixa = pendente(funcionario, 8);
        residuo.removerEstoque(5);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class, () -> service.aprovar(BAIXA_ID, admin()));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        assertEquals("Estoque insuficiente.", erro.getReason());
        assertEquals(5, residuo.getQuantidade());
        assertEquals(StatusBaixa.PENDENTE, baixa.getStatus());
        assertNull(baixa.getSaldoAnterior());
        assertNull(baixa.getAprovadaPor());
        verify(baixaEstoqueRepository, never()).save(any());
    }

    @Test
    void aprovarDuasVezesFalha() {
        pendente(funcionario, 3);
        service.aprovar(BAIXA_ID, admin());

        assertThrows(TransicaoInvalidaException.class, () -> service.aprovar(BAIXA_ID, admin()));
        assertEquals(7, residuo.getQuantidade());
    }

    @Test
    void removerPendenteApagaSemMexerNoEstoque() {
        BaixaEstoque baixa = pendente(funcionario, 3);

        service.remover(BAIXA_ID, admin());

        verify(baixaEstoqueRepository).delete(baixa);
        assertEquals(10, residuo.getQuantidade());
    }

    @Test
    void removerAprovadaFalha() {
        aprovada(3);

        assertThrows(TransicaoInvalidaException.class, () -> service.remover(BAIXA_ID, admin()));
        verify(baixaEstoqueRepository, never()).delete(any());
    }

    @Test
    void funcionarioNaoRemove() {
        pendente(funcionario, 3);

        assertStatus(HttpStatus.FORBIDDEN, () -> service.remover(BAIXA_ID, func()));
        verify(baixaEstoqueRepository, never()).delete(any());
    }

    @Test
    void cancelarAprovadaDevolveEstoqueERegistraQuemEQuando() {
        BaixaEstoque baixa = aprovada(3);
        assertEquals(7, residuo.getQuantidade());

        BaixaEstoqueResponseDTO resposta = service.cancelar(BAIXA_ID, admin());

        assertEquals(10, residuo.getQuantidade());
        assertEquals(StatusBaixa.CANCELADO, baixa.getStatus());
        assertSame(administrador, baixa.getCanceladaPor());
        assertNotNull(baixa.getDataCancelamento());
        assertEquals("Admin", resposta.canceladaPorNome());
    }

    @Test
    void cancelarPendenteFalha() {
        pendente(funcionario, 3);

        assertThrows(TransicaoInvalidaException.class, () -> service.cancelar(BAIXA_ID, admin()));
        assertEquals(10, residuo.getQuantidade());
    }

    @Test
    void cancelarDuasVezesFalha() {
        aprovada(3);
        service.cancelar(BAIXA_ID, admin());

        assertThrows(TransicaoInvalidaException.class, () -> service.cancelar(BAIXA_ID, admin()));
        assertEquals(10, residuo.getQuantidade());
    }

    @Test
    void funcionarioNaoCancela() {
        BaixaEstoque baixa = aprovada(3);

        assertStatus(HttpStatus.FORBIDDEN, () -> service.cancelar(BAIXA_ID, outroFunc()));
        assertEquals(StatusBaixa.APROVADO, baixa.getStatus());
        assertEquals(7, residuo.getQuantidade());
    }

    @Test
    void cancelarComResiduoInativoAindaDevolveEstoque() {
        BaixaEstoque baixa = aprovada(3);
        residuo.inativar();

        service.cancelar(BAIXA_ID, admin());

        assertEquals(10, residuo.getQuantidade());
        assertEquals(StatusBaixa.CANCELADO, baixa.getStatus());
    }
}
