package org.example.domain.dto.response;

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
        "statusCode",
        "statusDescription"
})
public class Status {

    @Schema(description = "Codigo estado petición")
    @JsonProperty("statusCode")
    private Integer statusCode;

    @Schema(description = "Descripción estado petición")
    @JsonProperty("statusDescription")
    private String statusDesc;

}
