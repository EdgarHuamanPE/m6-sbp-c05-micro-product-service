package com.tecsup.app.micro.product.service;


import com.tecsup.app.micro.product.client.User;
import com.tecsup.app.micro.product.client.UserClient;
import com.tecsup.app.micro.product.dto.CreateProductRequest;
import com.tecsup.app.micro.product.dto.Product;
import com.tecsup.app.micro.product.entity.ProductEntity;
import com.tecsup.app.micro.product.mapper.ProductMapper;
import com.tecsup.app.micro.product.repository.ProductRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper mapper;
    private final UserClient userClient;


    public Product getProductById(Long id){
        ProductEntity entity= productRepository.findById(id).orElse(null);
        User user = userClient.getUserById(entity.getCreatedBy());
        return mapper.toDomainWithUser(entity,user);
    }


    public List<Product> getAllProducts() {
        List<ProductEntity> entities = productRepository.findAll();
        return entities.stream()
                .map(entity ->
                        mapper.toDomainWithUser(
                                entity,
                                userClient.getUserById(entity.getCreatedBy())
                        )
                )
                .toList();
    }

    public Product saveProduct(CreateProductRequest createProductRequest) {

        ProductEntity entity=mapper.toEntityFromRequest(createProductRequest);
        ProductEntity entityout=productRepository.save(entity);
        User user = userClient.getUserById(entityout.getCreatedBy());
        return mapper.toDomainWithUser(entityout,user);
    }

    public void deleteProduct(Product product) {
        productRepository.delete(mapper.toEntity(product)
        );
    }

}
