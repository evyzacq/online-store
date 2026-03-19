package com.ecommerce.product.controller;

import com.ecommerce.product.service.ProductService;
import com.ecommerce.product.vo.PageResponse;
import com.ecommerce.product.vo.ProductListItemVO;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void listProductsReturnsWrappedResponse() throws Exception {
        given(productService.listProducts(any())).willReturn(new PageResponse<>(
                List.of(new ProductListItemVO(
                        1L,
                        "Aurora Silk",
                        "Minimal bridal tailoring",
                        1L,
                        "Minimal",
                        "Maison",
                        new BigDecimal("16800"),
                        new BigDecimal("18800"),
                        16,
                        128,
                        "hero.jpg")),
                1,
                1,
                12));

        mockMvc.perform(get("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1));
    }
}
