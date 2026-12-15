package kh.edu.istad.restapi.controller;

import jakarta.validation.Valid;
import kh.edu.istad.restapi.dto.BusinessAddDto;
import kh.edu.istad.restapi.dto.BusinessDto;
import kh.edu.istad.restapi.service.BusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses")
@RequiredArgsConstructor
public class BusinessController {
    private final BusinessService businessService;

    @GetMapping
    public List<BusinessDto> getAll() {
        return businessService.getAll();
    }

    @GetMapping("/{id}")
    public BusinessDto getById(@PathVariable UUID id) {
        return businessService.getById(id);
    }

    @PostMapping
    public ResponseEntity<BusinessDto> addNew(@Valid @RequestBody BusinessAddDto businessAddDto) {
        BusinessDto business = businessService.addNew(businessAddDto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(business.id()).toUri();
        return ResponseEntity.created(location).body(business);
    }
}
