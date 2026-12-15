package kh.edu.istad.restapi.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import kh.edu.istad.restapi.dto.ProductAddDto;
import kh.edu.istad.restapi.dto.ProductDto;
import kh.edu.istad.restapi.dto.ProductQuantityUpdateDto;
import kh.edu.istad.restapi.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public List<ProductDto> getAll(@RequestParam(required = false) Boolean available,
                                   @RequestParam(required = false) @PositiveOrZero Integer quantityGreaterThan) {
        return productService.getAll(available, quantityGreaterThan);
    }

    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable UUID id) {
        return productService.getById(id);
    }

    @PostMapping
    public ResponseEntity<ProductDto> addNew(@Valid @RequestBody ProductAddDto productAddDto) {
        ProductDto product = productService.addNew(productAddDto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(product.id()).toUri();
        return ResponseEntity.created(location).body(product);
    }

    @PutMapping("/{id}/quantity")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateQuantity(@PathVariable UUID id, @Valid @RequestBody ProductQuantityUpdateDto quantityUpdateDto) {
        productService.updateQuantity(id, quantityUpdateDto);
    }
}
