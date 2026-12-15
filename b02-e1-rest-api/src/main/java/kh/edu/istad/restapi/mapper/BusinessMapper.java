package kh.edu.istad.restapi.mapper;

import kh.edu.istad.restapi.dto.BusinessAddDto;
import kh.edu.istad.restapi.dto.BusinessDto;
import kh.edu.istad.restapi.model.Business;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BusinessMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    Business businessAddDtoToBusiness(BusinessAddDto businessAddDto);

    BusinessDto businessToBusinessDto(Business business);
}
