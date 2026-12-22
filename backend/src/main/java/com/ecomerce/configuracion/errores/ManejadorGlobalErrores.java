package com.ecomerce.configuracion.errores;

import com.ecomerce.configuracion.errores.personalizados.ApiException;
import com.ecomerce.configuracion.respuesta.BaseResponse;
import com.ecomerce.configuracion.respuesta.BaseResponse.ErrorCampo;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Convierte cualquier error en una BaseResponse con el código HTTP que corresponde. */
@RestControllerAdvice
public class ManejadorGlobalErrores extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalErrores.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<Object> errorPropio(ApiException ex) {
        return responder(ex.getEstado(), ex.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<Object> sinSesion(AuthenticationException ex) {
        return responder(HttpStatus.UNAUTHORIZED, "Tenés que iniciar sesión");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Object> sinPermiso(AccessDeniedException ex) {
        return responder(HttpStatus.FORBIDDEN, "No tenés permiso para esta acción");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Object> conflictoEnLaBase(DataIntegrityViolationException ex) {
        log.warn("La base de datos rechazó la operación", ex);
        return responder(HttpStatus.CONFLICT, "Los datos chocan con otros ya guardados");
    }

    /** El detalle queda en el log y no se le muestra al usuario. */
    @ExceptionHandler(Exception.class)
    ResponseEntity<Object> errorInesperado(Exception ex) {
        log.error("Error inesperado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode estado,
            WebRequest request) {
        List<ErrorCampo> errores =
                ex.getBindingResult().getFieldErrors().stream()
                        .map(e -> new ErrorCampo(e.getField(), e.getDefaultMessage()))
                        .toList();
        return ResponseEntity.status(estado)
                .headers(headers)
                .body(BaseResponse.error("Hay datos inválidos", errores));
    }

    /** Errores propios de Spring: ruta inexistente, JSON mal escrito, método no permitido, etc. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode estado,
            WebRequest request) {
        if (estado.is5xxServerError()) {
            log.error("Error inesperado", ex);
        }
        String mensaje =
                switch (estado.value()) {
                    case 404 -> "La ruta no existe";
                    case 405 -> "Método no permitido para esta ruta";
                    case 413 -> "El archivo es demasiado grande";
                    case 415 -> "El formato enviado no es compatible";
                    default ->
                            estado.is4xxClientError()
                                    ? "La petición no es válida"
                                    : "Ocurrió un error inesperado";
                };
        return ResponseEntity.status(estado).headers(headers).body(BaseResponse.error(mensaje));
    }

    private static ResponseEntity<Object> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(BaseResponse.error(mensaje));
    }
}
