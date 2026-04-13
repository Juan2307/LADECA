package org.example.domain.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ResponseUsuarioDto {

    private String usuarioId;

    private String nombre;

    private String apellido;

    private BigDecimal cedula;

    private String activo;

    private String estadoRegistro;

    private String usuarioCreacion;

    private String usuarioModificacion;

    private String fechaCreacion;

    private String fechaModificacion;

}
