package org.example.domain.dto.request;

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
public class RequestConsultUsuarioDto {

    private String usuarioId;

    private BigDecimal cedula;

    private String estado;

    private PageDto page;

}
