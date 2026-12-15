package kh.edu.istad.restapi.mapper;

import kh.edu.istad.restapi.dto.ProductAddDto;
import kh.edu.istad.restapi.dto.ProductDto;
import kh.edu.istad.restapi.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "business", ignore = true)
    Product productAddDtoToProduct(ProductAddDto productAddDto);

    @Mapping(target = "businessId", source = "business.id")
    ProductDto productToProductDto(Product product);
}
