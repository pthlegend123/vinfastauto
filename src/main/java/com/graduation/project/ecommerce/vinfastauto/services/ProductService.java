package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.ProductDto;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.PagedResponse;

public interface ProductService {

    PagedResponse<ProductDto> getAllProducts(int page, int size, String sortBy, String sortDir);

    ProductDto getProductByCode(String productCode);

}
