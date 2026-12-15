package kh.edu.istad.restapi.service;

import kh.edu.istad.restapi.dto.BusinessAddDto;
import kh.edu.istad.restapi.dto.BusinessDto;

import java.util.List;
import java.util.UUID;

public interface BusinessService {
    List<BusinessDto> getAll();

    BusinessDto getById(UUID id);

    BusinessDto addNew(BusinessAddDto businessAddDto);
}
