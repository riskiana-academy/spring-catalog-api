package com.budiluhur.spring.catalog.api.controller;

import com.budiluhur.spring.catalog.api.dto.ProductCreateRequest;
import com.budiluhur.spring.catalog.api.exception.GlobalExceptionHandler;
import com.budiluhur.spring.catalog.api.exception.ResourceNotFoundException;
import com.budiluhur.spring.catalog.api.model.Product;
import com.budiluhur.spring.catalog.api.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {
    private ProductService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(ProductService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new ProductController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void listsProducts() throws Exception {
        when(service.getAllProducts()).thenReturn(List.of(new Product("PRD-01", "Mouse", 150000.0)));
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"id\":\"PRD-01\"")));
    }

    @Test
    void createsValidProduct() throws Exception {
        when(service.createProduct(any(ProductCreateRequest.class)))
                .thenReturn(new Product("PRD-01", "Mouse", 150000.0));
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"PRD-01\",\"name\":\"Mouse\",\"price\":150000}"))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("\"name\":\"Mouse\"")));
        verify(service).createProduct(any(ProductCreateRequest.class));
    }

    @Test
    void returnsFieldErrorsForInvalidProduct() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\" \",\"name\":\"\",\"price\":100}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("\"id\":\"ID produk wajib diisi\"")))
                .andExpect(content().string(containsString("\"name\":\"Nama produk tidak boleh kosong\"")))
                .andExpect(content().string(containsString("\"price\":\"Harga minimal Rp 1.000\"")));
        verifyNoInteractions(service);
    }

    @Test
    void rejectsMissingPrice() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"PRD-01\",\"name\":\"Mouse\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("\"price\":\"Harga produk wajib diisi\"")));
        verifyNoInteractions(service);
    }

    @Test
    void reportsMissingProduct() throws Exception {
        when(service.getProductById("missing")).thenThrow(new ResourceNotFoundException("Produk tidak ditemukan"));
        mvc.perform(get("/api/products/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("\"error\":\"Produk tidak ditemukan\"")));
    }

}
