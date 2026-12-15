package kh.edu.istad.restapi.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductAddDto(
        @NotBlank @Size(max = 20) String skuCode,
        @NotBlank @Size(max = 50) String name,
        @Size(max = 255) String description,
        @NotNull @PositiveOrZero @Digits(integer = 36, fraction = 2) BigDecimal price,
        @NotNull @PositiveOrZero Integer quantity,
        @NotNull Boolean isAvailable,
        @NotNull UUID businessId
) {
}
