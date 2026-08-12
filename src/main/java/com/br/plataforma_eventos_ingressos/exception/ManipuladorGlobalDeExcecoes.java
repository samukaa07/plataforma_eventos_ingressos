package com.br.plataforma_eventos_ingressos.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Centraliza o tratamento de excecoes para que o cliente da API sempre receba
 * uma resposta previsivel, nunca uma stacktrace crua.
 */
@RestControllerAdvice
public class ManipuladorGlobalDeExcecoes {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<RespostaDeErro> tratarRecursoNaoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<RespostaDeErro> tratarAcessoNegado(AcessoNegadoException ex, HttpServletRequest request) {
        return construir(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<RespostaDeErro> tratarAcessoNegadoSpring(AccessDeniedException ex, HttpServletRequest request) {
        return construir(HttpStatus.FORBIDDEN, "Voce nao tem permissao para acessar este recurso.", request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<RespostaDeErro> tratarCredenciaisInvalidas(BadCredentialsException ex, HttpServletRequest request) {
        return construir(HttpStatus.UNAUTHORIZED, "Email ou senha invalidos.", request);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<RespostaDeErro> tratarRegraDeNegocio(RegraDeNegocioException ex, HttpServletRequest request) {
        return construir(ex.getStatus(), ex.getMessage(), request);
    }

    @ExceptionHandler(IntegracaoExternaException.class)
    public ResponseEntity<RespostaDeErro> tratarIntegracaoExterna(IntegracaoExternaException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_GATEWAY, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaDeErro> tratarValidacao(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return construir(HttpStatus.BAD_REQUEST, mensagem.isBlank() ? "Dados invalidos." : mensagem, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<RespostaDeErro> tratarIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespostaDeErro> tratarErroGenerico(Exception ex, HttpServletRequest request) {
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado. Tente novamente mais tarde.", request);
    }

    private ResponseEntity<RespostaDeErro> construir(HttpStatus status, String mensagem, HttpServletRequest request) {
        RespostaDeErro corpo = new RespostaDeErro(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
