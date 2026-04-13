package org.example.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class RequestSaveAndUpdateUsuarioDto {

    @NotNull
    @NotEmpty
    private String usuarioId;

    @NotNull
    @NotEmpty
    private String nombre;

    @NotNull
    @NotEmpty
    private String apellido;

    @NotNull
    private BigDecimal cedula;

    @NotNull
    @NotEmpty
    private String activo;

    @NotNull
    @NotEmpty
    private String estadoRegistro;

    private String usuarioCreacion;

    private String usuarioModificacion;

    @JsonIgnore
    private String fechaCreacion;

    @JsonIgnore
    private String fechaModificacion;

}
