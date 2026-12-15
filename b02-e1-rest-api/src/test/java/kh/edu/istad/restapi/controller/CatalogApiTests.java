package kh.edu.istad.restapi.controller;

import kh.edu.istad.restapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CatalogApiTests {
    private static final String BUSINESSES = "/api/v1/businesses";
    private static final String PRODUCTS = "/api/v1/products";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createsBusinessAndProductThenUpdatesAndFiltersQuantity() throws Exception {
        String businessPath = createBusiness("Business " + UUID.randomUUID());
        String businessId = businessPath.substring(BUSINESSES.length() + 1);
        mvc.perform(get(businessPath)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(businessId));
        mvc.perform(get(BUSINESSES)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')]".formatted(businessId)).isNotEmpty());

        String location = mvc.perform(post(PRODUCTS).contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("SKU-" + UUID.randomUUID().toString().substring(0, 12), businessId)))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.businessId").value(businessId))
                .andExpect(jsonPath("$.quantity").value(10))
                .andReturn().getResponse().getHeader(HttpHeaders.LOCATION);
        String productPath = URI.create(location).getPath();
        String productId = productPath.substring(PRODUCTS.length() + 1);
        String matchingProduct = "$[?(@.id == '%s')]".formatted(productId);

        mvc.perform(get(PRODUCTS).param("quantityGreaterThan", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath(matchingProduct).isEmpty());
        mvc.perform(get(PRODUCTS).param("available", "false"))
                .andExpect(status().isOk()).andExpect(jsonPath(matchingProduct).isEmpty());
        mvc.perform(put(productPath + "/quantity").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":12}
                                """))
                .andExpect(status().isNoContent());
        mvc.perform(get(productPath)).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(12));
        mvc.perform(get(PRODUCTS)).andExpect(status().isOk())
                .andExpect(jsonPath(matchingProduct).isNotEmpty());
        mvc.perform(get(PRODUCTS).param("available", "true").param("quantityGreaterThan", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath(matchingProduct).isNotEmpty());
    }

    @Test
    void rejectsNegativeQuantityAndReportsMissingRecords() throws Exception {
        String missingId = UUID.randomUUID().toString();
        mvc.perform(put(PRODUCTS + "/{id}/quantity", missingId).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":-1}
                                """))
                .andExpect(status().isBadRequest());
        mvc.perform(get(PRODUCTS).param("quantityGreaterThan", "-1"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(PRODUCTS + "/{id}/quantity", missingId).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity":12}
                                """))
                .andExpect(status().isNotFound());
        mvc.perform(post(PRODUCTS).contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("UNKNOWN-BUSINESS", missingId)))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateBusinessBrand() throws Exception {
        String brand = "Business " + UUID.randomUUID();
        createBusiness(brand);
        mvc.perform(post(BUSINESSES).contentType(MediaType.APPLICATION_JSON).content(businessJson(brand)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Business brand already exists"));
    }

    @Test
    void rejectsDuplicateProductSku() throws Exception {
        String businessPath = createBusiness("Business " + UUID.randomUUID());
        String businessId = businessPath.substring(BUSINESSES.length() + 1);
        String product = productJson("SKU-" + UUID.randomUUID().toString().substring(0, 12), businessId);
        mvc.perform(post(PRODUCTS).contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isCreated());
        mvc.perform(post(PRODUCTS).contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Product SKU already exists"));
    }

    @Test
    void countsUsers() throws Exception {
        mvc.perform(get("/api/v1/users/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(Math.toIntExact(userRepository.count())));
    }

    private String createBusiness(String brand) throws Exception {
        String location = mvc.perform(post(BUSINESSES).contentType(MediaType.APPLICATION_JSON)
                        .content(businessJson(brand)))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.brand").value(brand))
                .andReturn().getResponse().getHeader(HttpHeaders.LOCATION);
        return URI.create(location).getPath();
    }

    private String businessJson(String brand) {
        return """
                {"brand":"%s","isActive":true}
                """.formatted(brand);
    }

    private String productJson(String sku, String businessId) {
        return """
                {"skuCode":"%s","name":"Iced coffee","price":5000,"quantity":10,"isAvailable":true,"businessId":"%s"}
                """.formatted(sku, businessId);
    }
}
