package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductQuery;
import com.ecommerce.product.dto.RecommendRequest;
import com.ecommerce.product.vo.CategoryVO;
import com.ecommerce.product.vo.PageResponse;
import com.ecommerce.product.vo.ProductDetailVO;
import com.ecommerce.product.vo.ProductListItemVO;
import java.util.List;

public interface ProductService {

    PageResponse<ProductListItemVO> listProducts(ProductQuery query);

    ProductDetailVO getProductDetail(Long id);

    List<CategoryVO> listCategories();

    List<ProductListItemVO> recommendProducts(RecommendRequest request);
}
