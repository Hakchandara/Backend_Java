package kh.edu.istad.restapi.service.impl;

import kh.edu.istad.restapi.dto.BusinessAddDto;
import kh.edu.istad.restapi.dto.BusinessDto;
import kh.edu.istad.restapi.mapper.BusinessMapper;
import kh.edu.istad.restapi.model.Business;
import kh.edu.istad.restapi.repository.BusinessRepository;
import kh.edu.istad.restapi.service.BusinessService;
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
public class BusinessServiceImpl implements BusinessService {
    private final BusinessRepository businessRepository;
    private final BusinessMapper businessMapper;

    @Override
    public List<BusinessDto> getAll() {
        return businessRepository.findAll().stream().map(businessMapper::businessToBusinessDto).toList();
    }

    @Override
    public BusinessDto getById(UUID id) {
        return businessRepository.findById(id).map(businessMapper::businessToBusinessDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));
    }

    @Override
    @Transactional
    public BusinessDto addNew(BusinessAddDto businessAddDto) {
        Business business = businessMapper.businessAddDtoToBusiness(businessAddDto);
        try {
            return businessMapper.businessToBusinessDto(businessRepository.saveAndFlush(business));
        } catch (DataIntegrityViolationException exception) {
            throw UniqueConstraintConflict.translate(exception, "Business brand already exists");
        }
    }
}
