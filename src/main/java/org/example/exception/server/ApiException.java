package org.example.exception.server;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L; // Change for autogenerate

    private final String code;

    private final HttpStatus httpStatus;

    private final String message;

}
