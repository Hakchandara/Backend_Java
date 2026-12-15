package kh.edu.istad.restapi.dto;

import java.util.UUID;

public record BusinessDto(UUID id, String brand, String description, Boolean isActive) {
}
