package org.example.domain.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PageDto {

    @Min(value = 1)
    @NotNull
    private Integer page;

    @Min(value = 1)
    @NotNull
    private Integer size;

}
