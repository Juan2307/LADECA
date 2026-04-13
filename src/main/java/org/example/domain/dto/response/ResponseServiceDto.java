package org.example.domain.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({
        "status",
        "data"
})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseServiceDto {

    @Schema(description = "Información del estado de la petición")
    @JsonProperty("status")
    private Status status;

    @Schema(description = "Datos de respuesta", example = "[]")
    @JsonProperty("data")
    private Object datosRespuesta;

}
