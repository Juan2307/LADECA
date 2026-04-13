package org.example.util;

import org.example.domain.dto.response.ResponseServiceDto;
import org.example.domain.dto.response.Status;
import org.springframework.stereotype.Component;

@Component
public class RequestResponseUtils {

    public ResponseServiceDto construirRespuesta(Integer codigoRespuesta, String descripcionRespuesta, Object datosRespuesta) {

        return ResponseServiceDto.builder()
                .status(Status.builder()
                        .statusCode(codigoRespuesta)
                        .statusDesc(descripcionRespuesta)
                        .build())
                .datosRespuesta(datosRespuesta)
                .build();

    }

}
