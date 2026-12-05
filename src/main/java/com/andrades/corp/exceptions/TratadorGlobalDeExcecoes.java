package com.andrades.corp.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;


@RestControllerAdvice
public class TratadorGlobalDeExcecoes {

    private static final Logger logger = LoggerFactory.getLogger(TratadorGlobalDeExcecoes.class);

    @ExceptionHandler(ElementoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(ElementoNaoEncontradoException ex) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ElementoDuplicadoException.class)
    public ResponseEntity<ErroResposta> tratarDuplicado(ElementoDuplicadoException ex) {
        return montar(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getDefaultMessage()).collect(Collectors.joining(", "));

        return montar(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResposta> tratarStatus(ResponseStatusException ex) {

        String motivo = ex.getReason() != null ? ex.getReason() : "Erro ao processar a requisição.";

        return montar(ex.getStatusCode(), motivo);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarGenerica(Exception ex) {
        logger.error("Erro inesperado ao processar a requisição", ex);

        return montar(HttpStatus.INTERNAL_SERVER_ERROR,"Erro interno.");
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErroResposta> tratarRequisicaoInvalida(Exception ex) {
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResposta> tratarRecursoInexistente(NoResourceFoundException ex) {
        return montar(HttpStatus.NOT_FOUND, "Recurso não encontrado.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResposta> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex) {
        return montar(HttpStatus.METHOD_NOT_ALLOWED, "Método não suportado para este endereço.");
    }

    @ExceptionHandler(TransicaoInvalidaException.class)
    public ResponseEntity<ErroResposta> tratarTransicaoInvalida(TransicaoInvalidaException ex) {
        return montar(HttpStatus.CONFLICT, ex.getMessage());
    }

    private ResponseEntity<ErroResposta> montar (HttpStatusCode status, String mensagem) {
        ErroResposta corpo = new ErroResposta(status.value(), mensagem, LocalDateTime.now());

        return ResponseEntity.status(status).body(corpo);
    }
}
