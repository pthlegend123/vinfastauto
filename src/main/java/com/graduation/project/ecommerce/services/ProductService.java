package com.graduation.project.ecommerce.services;

import com.graduation.project.ecommerce.dtos.ProductDto;
import com.graduation.project.ecommerce.dtos.response.PagedResponse;

public interface ProductService {

    PagedResponse<ProductDto> getAllProducts(int page, int size, String sortBy, String sortDir);

    ProductDto getProductByCode(String productCode);

}
