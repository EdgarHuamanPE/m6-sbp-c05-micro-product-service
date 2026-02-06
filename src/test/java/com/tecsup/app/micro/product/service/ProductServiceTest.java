package com.tecsup.app.micro.product.service;

import com.tecsup.app.micro.product.client.UserClient;
import com.tecsup.app.micro.product.dto.CreateProductRequest;
import com.tecsup.app.micro.product.dto.Product;
import com.tecsup.app.micro.product.entity.ProductEntity;
import com.tecsup.app.micro.product.mapper.ProductMapper;
import com.tecsup.app.micro.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class ProductServiceTest {

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private UserClient userClient;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductMapper mapper;

    @Test
    void getProductById() {
        Long ID = 1L;
        String NAME = "Laptop";

        Product productMock = Product.builder()
                .id(ID)
                .name(NAME)
                .build();

        ProductEntity entity = mapper.toEntity(productMock);

        when(productRepository.findById(ID)).thenReturn(Optional.of(entity));
        when(userClient.getUserById(any())).thenReturn(null); // usuario simulado

        Product result = productService.getProductById(ID);

        assertNotNull(result);
        assertEquals(ID, result.getId());
        assertEquals(NAME, result.getName());

        verify(productRepository, times(1)).findById(ID);
        verify(userClient, times(1)).getUserById(any());
    }

    @Test
    void getAllProducts() {
        Product p1 = Product.builder().id(1L).name("Laptop").build();
        Product p2 = Product.builder().id(2L).name("Mouse").build();

        when(productRepository.findAll()).thenReturn(
                List.of(mapper.toEntity(p1), mapper.toEntity(p2))
        );
        when(userClient.getUserById(any())).thenReturn(null);

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
        assertEquals("Laptop", products.get(0).getName());
        assertEquals("Mouse", products.get(1).getName());
    }

    @Test
    void saveProduct() {
        // DTO de creación
        CreateProductRequest newProductRequest = CreateProductRequest.builder()
                .name("Teclado")
                .build();

        // Entity que simula lo que hace el mapper
        ProductEntity entity = mapper.toEntityFromRequest(newProductRequest);

        when(productRepository.save(any(ProductEntity.class))).thenAnswer(invocation -> {
            ProductEntity e = invocation.getArgument(0);
            e.setId(10L); // simular ID asignado por BD
            return e;
        });

        Product saved = productService.saveProduct(newProductRequest);

        assertNotNull(saved);
        assertEquals(10L, saved.getId());
        assertEquals("Teclado", saved.getName());

        verify(productRepository, times(1)).save(any());
    }


    @Test
    void deleteProduct() {
        Product product = Product.builder().id(5L).name("DeleteMe").build();
        productService.deleteProduct(product);
        verify(productRepository, times(1)).delete(mapper.toEntity(product));
    }
}