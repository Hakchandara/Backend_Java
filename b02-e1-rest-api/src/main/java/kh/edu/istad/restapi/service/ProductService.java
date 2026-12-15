package kh.edu.istad.restapi.service;

import kh.edu.istad.restapi.dto.ProductAddDto;
import kh.edu.istad.restapi.dto.ProductDto;
import kh.edu.istad.restapi.dto.ProductQuantityUpdateDto;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    List<ProductDto> getAll(Boolean available, Integer quantityGreaterThan);

    ProductDto getById(UUID id);

    ProductDto addNew(ProductAddDto productAddDto);

    void updateQuantity(UUID id, ProductQuantityUpdateDto quantityUpdateDto);
}
