package kh.edu.istad.restapi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductQuantityUpdateDto(@NotNull @PositiveOrZero Integer quantity) {
}
