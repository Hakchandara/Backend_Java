package kh.edu.istad.restapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BusinessAddDto(
        @NotBlank @Size(max = 100) String brand,
        @Size(max = 255) String description,
        @NotNull Boolean isActive
) {
}
