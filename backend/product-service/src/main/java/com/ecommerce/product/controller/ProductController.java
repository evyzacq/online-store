package com.ecommerce.product.controller;

import com.ecommerce.common.response.ApiResponse;
import com.ecommerce.product.dto.ProductQuery;
import com.ecommerce.product.dto.RecommendRequest;
import com.ecommerce.product.service.ProductService;
import com.ecommerce.product.vo.CategoryVO;
import com.ecommerce.product.vo.PageResponse;
import com.ecommerce.product.vo.ProductDetailVO;
import com.ecommerce.product.vo.ProductListItemVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public ApiResponse<PageResponse<ProductListItemVO>> listProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "sales") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        return ApiResponse.success(productService.listProducts(
                new ProductQuery(page, pageSize, categoryId, keyword, sortBy, sortOrder)));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<ProductDetailVO> getProduct(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductDetail(id));
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryVO>> listCategories() {
        return ApiResponse.success(productService.listCategories());
    }

    @PostMapping("/products/recommend")
    public ApiResponse<List<ProductListItemVO>> recommend(@RequestBody(required = false) RecommendRequest request) {
        return ApiResponse.success(productService.recommendProducts(request));
    }
}
