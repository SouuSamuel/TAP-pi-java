package br.com.conexaomusas.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import br.com.conexaomusas.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;

/** Converte as exceções em JSON com status HTTP adequado. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Bean Validation (@Valid) — 400 com a mensagem de cada campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(
        MethodArgumentNotValidException ex, HttpServletRequest req
    ) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        return montar(HttpStatus.BAD_REQUEST, "Dados inválidos", req, campos);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(
        RecursoNaoEncontradoException ex, HttpServletRequest req
    ) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> regraNegocio(
        RegraNegocioException ex, HttpServletRequest req
    ) {
        return montar(ex.getStatus(), ex.getMessage(), req, null);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResponse> responseStatus(
        ResponseStatusException ex, HttpServletRequest req
    ) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return montar(status, ex.getReason(), req, null);
    }

    /** JSON mal formado ou enum inválido (ex.: "tipo": "VENDEDORA"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> jsonInvalido(
        HttpMessageNotReadableException ex, HttpServletRequest req
    ) {
        return montar(HttpStatus.BAD_REQUEST,
            "JSON inválido ou com valor não permitido", req, null);
    }

    /** ID na URL que não é número (ex.: /api/lojas/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(
        MethodArgumentTypeMismatchException ex, HttpServletRequest req
    ) {
        return montar(HttpStatus.BAD_REQUEST,
            "Parâmetro inválido: " + ex.getName(), req, null);
    }

    /** Violação de FK/UNIQUE que escapou das regras do Service. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> integridade(
        DataIntegrityViolationException ex, HttpServletRequest req
    ) {
        return montar(HttpStatus.CONFLICT,
            "Operação viola a integridade dos dados (chave estrangeira ou valor único)", req, null);
    }

    private ResponseEntity<ErroResponse> montar(
        HttpStatus status, String mensagem, HttpServletRequest req, Map<String, String> campos
    ) {
        ErroResponse corpo = new ErroResponse(
            status.value(),
            status.getReasonPhrase(),
            mensagem,
            req.getRequestURI(),
            LocalDateTime.now(),
            campos
        );
        return ResponseEntity.status(status).body(corpo);
    }
}
