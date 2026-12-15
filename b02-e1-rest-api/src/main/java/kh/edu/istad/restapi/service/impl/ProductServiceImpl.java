package kh.edu.istad.restapi.service.impl;

import kh.edu.istad.restapi.dto.ProductAddDto;
import kh.edu.istad.restapi.dto.ProductDto;
import kh.edu.istad.restapi.dto.ProductQuantityUpdateDto;
import kh.edu.istad.restapi.mapper.ProductMapper;
import kh.edu.istad.restapi.model.Business;
import kh.edu.istad.restapi.model.Product;
import kh.edu.istad.restapi.repository.BusinessRepository;
import kh.edu.istad.restapi.repository.ProductRepository;
import kh.edu.istad.restapi.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final BusinessRepository businessRepository;
    private final ProductMapper productMapper;

    @Override
    public List<ProductDto> getAll(Boolean available, Integer quantityGreaterThan) {
        return productRepository.findByFilters(available, quantityGreaterThan).stream()
                .map(productMapper::productToProductDto).toList();
    }

    @Override
    public ProductDto getById(UUID id) {
        return productRepository.findById(id).map(productMapper::productToProductDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @Override
    @Transactional
    public ProductDto addNew(ProductAddDto productAddDto) {
        Business business = businessRepository.findById(productAddDto.businessId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));
        Product product = productMapper.productAddDtoToProduct(productAddDto);
        product.setBusiness(business);
        try {
            return productMapper.productToProductDto(productRepository.saveAndFlush(product));
        } catch (DataIntegrityViolationException exception) {
            throw UniqueConstraintConflict.translate(exception, "Product SKU already exists");
        }
    }

    @Override
    @Transactional
    public void updateQuantity(UUID id, ProductQuantityUpdateDto quantityUpdateDto) {
        if (productRepository.updateProductQuantity(id, quantityUpdateDto.quantity()) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
    }
}
