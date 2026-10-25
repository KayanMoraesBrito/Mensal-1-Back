package com.loja.ropa.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductUpdateDTO(
        @NotBlank String name,
        @NotBlank String category,
        String size,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotNull @Min(0) Integer stock,
        @Size(max = 1000) String description,
        @Pattern(regexp = "(?i)^https?://\\S+$", message = "A URL da imagem deve começar com http:// ou https://.")
        @Size(max = 2048) String imageUrl
) {}
