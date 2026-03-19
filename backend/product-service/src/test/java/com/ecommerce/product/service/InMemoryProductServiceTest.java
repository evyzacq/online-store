package com.ecommerce.product.service;

import com.ecommerce.common.constants.ErrorCodes;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.product.dto.ProductQuery;
import com.ecommerce.product.dto.RecommendRequest;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryProductServiceTest {

    private final InMemoryProductService service = new InMemoryProductService();

    @Test
    void listProductsAndDetailAreStable() {
        var page = service.listProducts(new ProductQuery(1, 2, null, "lace", "sales", "desc"));

        assertThat(page.total()).isGreaterThan(0);
        assertThat(page.list()).isNotEmpty();

        var detail = service.getProductDetail(1001L);
        assertThat(detail.skus()).hasSize(2);
        assertThat(detail.relatedProducts()).hasSize(1);
    }

    @Test
    void recommendReturnsConfiguredSize() {
        var recommendations = service.recommendProducts(new RecommendRequest(null, 3));

        assertThat(recommendations).hasSize(3);
    }

    @Test
    void missingProductUsesBusinessError() {
        assertThatThrownBy(() -> service.getProductDetail(9999L))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getCode()).isEqualTo(ErrorCodes.PRODUCT_NOT_FOUND));
    }
}
