package org.example.web;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.UnexpectedTypeException;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.dto.response.ResponseServiceDto;
import org.example.exception.business.BusinessException;
import org.example.exception.server.ApiException;
import org.example.util.RequestResponseUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.NoSuchElementException;

@Slf4j
@RestControllerAdvice
public class AdviceController {

    //region Private Fields

    @Autowired
    private RequestResponseUtils requestResponseUtils;

    //endregion

    //region Public Methods

    /* =========================
       EXCEPCIONES PERSONALIZADAS
       ========================= */

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ResponseServiceDto> handleApiException(ApiException ex) {

        ResponseServiceDto response = requestResponseUtils.construirRespuesta(
                Integer.parseInt(ex.getCode()),
                ex.getMessage(),
                null
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseServiceDto> handleBusinessException(BusinessException ex) {

        ResponseServiceDto response = requestResponseUtils.construirRespuesta(
                Integer.parseInt(ex.getCode()),
                ex.getMessage(),
                null
        );

        return ResponseEntity.status(Integer.parseInt(ex.getCode())).body(response);
    }

    /* =========================
       EXCEPCIONES HTTP
       ========================= */

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ResponseServiceDto> handleNotFound() {

        log.info("Método inválido, no existe");

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(requestResponseUtils.construirRespuesta(
                        HttpStatus.NOT_FOUND.value(),
                        HttpStatus.NOT_FOUND.getReasonPhrase(),
                        null
                ));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseServiceDto> handleMethodNotAllowed() {

        log.info("Método no compatible con la URI");

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(requestResponseUtils.construirRespuesta(
                        HttpStatus.METHOD_NOT_ALLOWED.value(),
                        HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase(),
                        null
                ));
    }

    /* =========================
       EXCEPCIONES DE VALIDACIÓN
       ========================= */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseServiceDto> handleValidationException() {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(requestResponseUtils.construirRespuesta(
                        HttpStatus.BAD_REQUEST.value(),
                        HttpStatus.BAD_REQUEST.getReasonPhrase(),
                        null
                ));
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            UnexpectedTypeException.class
    })
    public ResponseEntity<ResponseServiceDto> handleBadRequestExceptions() {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(requestResponseUtils.construirRespuesta(
                        HttpStatus.BAD_REQUEST.value(),
                        HttpStatus.BAD_REQUEST.getReasonPhrase(),
                        null
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseServiceDto> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {

        Throwable cause = ex.getMostSpecificCause();

        if (cause instanceof JsonParseException ||
                cause instanceof IllegalArgumentException ||
                cause instanceof InvalidFormatException) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(requestResponseUtils.construirRespuesta(
                            HttpStatus.BAD_REQUEST.value(),
                            HttpStatus.BAD_REQUEST.getReasonPhrase(),
                            null
                    ));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(requestResponseUtils.construirRespuesta(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                        null
                ));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ResponseServiceDto> handleNoSuchElement() {

        log.info("Los criterios de consulta no generan información");

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .body(requestResponseUtils.construirRespuesta(
                        HttpStatus.PARTIAL_CONTENT.value(),
                        HttpStatus.PARTIAL_CONTENT.getReasonPhrase(),
                        null
                ));
    }

    /* =========================
       EXCEPCIÓN GENÉRICA (SIEMPRE AL FINAL)
       ========================= */

//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ResponseServiceDto> handleGenericException() {
//
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(requestResponseUtils.construirRespuesta(
//                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
//                        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
//                        null
//                ));
//    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseServiceDto> handleGenericException(Exception ex) {
        log.error("Error genérico capturado: {}", ex.getMessage(), ex); // ← agrega esto
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(requestResponseUtils.construirRespuesta(
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                        null
                ));
    }

    //endregion

}
