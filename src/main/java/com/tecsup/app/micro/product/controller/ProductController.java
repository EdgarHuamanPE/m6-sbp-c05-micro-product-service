package com.tecsup.app.micro.product.controller;


import com.tecsup.app.micro.product.dto.CreateProductRequest;
import com.tecsup.app.micro.product.dto.Product;
import com.tecsup.app.micro.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ProductService productService;

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id){
        log.info("Rest request to get product by id:{}",id);
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/")
    public ResponseEntity<List<Product>> getAllProduct(){
        log.info("REST  request  to get all  user ");
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PostMapping
    public ResponseEntity<?> createProduct( @RequestBody CreateProductRequest createProductRequest) {
        Product savedEntity=null;
        try {
            if (createProductRequest == null
                    || createProductRequest.getName() == null
                    || createProductRequest.getDescription() == null
                    || createProductRequest.getPrice() == null
                    || createProductRequest.getStock() == null
                    || createProductRequest.getCategory() == null
                    || createProductRequest.getUserID() == null)
            {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("A field is missing ");
            }
            savedEntity = productService.saveProduct(createProductRequest);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error make the product");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEntity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable String id) {
        if (id == null || id.isBlank() || !id.matches("\\d+")) { // Solo números
            return ResponseEntity
                    .badRequest()
                    .body("Not found product with ID or bad ID ");
        }
        try{
            Long idReal = Long.parseLong(id);
            Product existingProduct = productService.getProductById(idReal);
            productService.deleteProduct(existingProduct);
            return ResponseEntity.ok("Product Deleted with ID: "+idReal);
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error Delete the product");
        }
    }

}
