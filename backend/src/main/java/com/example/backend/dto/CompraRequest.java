package com.example.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CompraRequest(
        @NotBlank
        @Pattern(regexp = "[0-9a-fA-F-]{36}")
        String referencia,

        @NotEmpty
        @Size(max = 50)
        List<@NotNull @Valid Item> productos,

        @NotBlank
        @Size(max = 150)
        String calle,

        @NotBlank
        @Size(max = 20)
        String numero,

        @NotNull
        @Positive
        Long comunaId
) {
    public record Item(
            @NotNull @Positive Long productoId,
            @NotNull @Min(1) @Max(1000) Integer cantidad
    ) {}
}