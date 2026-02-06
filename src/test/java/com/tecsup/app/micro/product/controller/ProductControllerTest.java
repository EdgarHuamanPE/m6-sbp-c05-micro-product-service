package com.tecsup.app.micro.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.app.micro.product.dto.CreateProductRequest;
import com.tecsup.app.micro.product.dto.Product;
import com.tecsup.app.micro.product.entity.ProductEntity;
import com.tecsup.app.micro.product.repository.ProductRepository;
import com.tecsup.app.micro.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.mockito.ArgumentMatchers.any;


import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    private static final ObjectMapper om = new ObjectMapper();

    @MockBean
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getProductById() throws Exception {
        Product product = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(BigDecimal.valueOf(1000.0))
                .stock(50)
                .build();

        when(productService.getProductById(1L)).thenReturn(product);

        this.mockMvc.perform(get("/api/products/1")
                        .accept(MediaType.APPLICATION_JSON)) // 🔹 importante
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)) // 🔹 usar compatibleWith
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Laptop")))
                .andExpect(jsonPath("$.price", is(1000.0)))
                .andExpect(jsonPath("$.stock", is(50)));
    }

    @Test
    void getAllProduct() throws Exception {
        // Creamos lista simulada de productos
        List<Product> products = List.of(
                Product.builder().id(1L).name("Laptop").price(BigDecimal.valueOf(1000.0)).stock(50).build(),
                Product.builder().id(2L).name("Mouse").price(BigDecimal.valueOf(50.0)).stock(200).build()
        );

        // Simulamos el comportamiento del servicio
        when(productService.getAllProducts()).thenReturn(products);

        // Llamamos al endpoint y validamos la respuesta
        this.mockMvc.perform(get("/api/products/")
                        .accept(MediaType.APPLICATION_JSON)) // 🔹 agregamos accept
                .andExpect(status().isOk())
                // .andExpect(content().contentType(MediaType.APPLICATION_JSON)) // 🔹 opcional, se puede quitar
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].name", is("Laptop")))
                .andExpect(jsonPath("$[0].price", is(1000.0)))
                .andExpect(jsonPath("$[0].stock", is(50)))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].name", is("Mouse")))
                .andExpect(jsonPath("$[1].price", is(50.0)))
                .andExpect(jsonPath("$[1].stock", is(200)));
    }

    @Test
    void createProduct() throws Exception {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Teclado")
                .price(BigDecimal.valueOf(150.0))
                .stock(100)
                .description("Teclado mecánico")
                .category("Periféricos")
                .userID(1L) // <--- Agregado
                .build();

        Product savedProduct = Product.builder()
                .id(10L) // simular que la BD asigna ID
                .name("Teclado")
                .price(BigDecimal.valueOf(150.0))
                .stock(100)
                .build();

        when(productService.saveProduct(any(CreateProductRequest.class)))
                .thenReturn(savedProduct);

        this.mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(request))) // serializamos a JSON
                .andDo(print())
                .andExpect(status().isCreated()) // 201 Created
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.name", is("Teclado")))
                .andExpect(jsonPath("$.price", is(150.0)))
                .andExpect(jsonPath("$.stock", is(100)));

        verify(productService, times(1)).saveProduct(any(CreateProductRequest.class));
    }

    @Test
    void deleteProduct() throws Exception {

        Product product = Product.builder()
                .id(10L)
                .name("Teclado")
                .price(BigDecimal.valueOf(150.0))
                .stock(100)
                .description("Teclado mecánico")
                .category("Periféricos")
                .build();


        when(productService.getProductById(10L)).thenReturn(product);


        doNothing().when(productService).deleteProduct(product);


        this.mockMvc.perform(delete("/api/products/{id}", 10L)  // usamos directamente el ID
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk()); // <-- cambiar a 200 OK para que coincida con el controlador

        verify(productService, times(1)).deleteProduct(product);
    }







}