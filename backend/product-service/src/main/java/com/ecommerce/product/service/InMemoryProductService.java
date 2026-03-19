package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductQuery;
import com.ecommerce.product.dto.RecommendRequest;
import com.ecommerce.common.constants.ErrorCodes;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.product.model.Category;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.vo.CategoryVO;
import com.ecommerce.product.vo.PageResponse;
import com.ecommerce.product.vo.ProductDetailVO;
import com.ecommerce.product.vo.ProductListItemVO;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class InMemoryProductService implements ProductService {

    private final List<Category> categories = List.of(
            new Category(1L, "A-Line", 0L, 1, "https://example.com/categories/a-line.png"),
            new Category(2L, "Ball Gown", 0L, 1, "https://example.com/categories/ball-gown.png"),
            new Category(3L, "Mermaid", 0L, 1, "https://example.com/categories/mermaid.png"));

    private final List<Product> products = List.of(
            new Product(1001L, "Celeste", "Handmade lace wedding dress", 1L, "A-Line", 1L, "Maison", bd("12980"), bd("16980"), 18, 286, hero("celeste"), images("celeste"), "Elegant and light silhouette", "Detailed lace and satin craftsmanship"),
            new Product(1002L, "Opal", "Royal ball gown with train", 2L, "Ball Gown", 1L, "Maison", bd("18980"), bd("23980"), 10, 198, hero("opal"), images("opal"), "Grand ceremony style", "Layered tulle and crystal beadwork"),
            new Product(1003L, "Marina", "Slim mermaid silhouette", 3L, "Mermaid", 2L, "Atelier", bd("15880"), bd("19880"), 12, 164, hero("marina"), images("marina"), "Sculpted elegant fit", "Soft satin with subtle sparkle"),
            new Product(1004L, "Luna", "Minimal modern bridal dress", 1L, "A-Line", 2L, "Atelier", bd("11680"), bd("15280"), 22, 312, hero("luna"), images("luna"), "Clean silhouette for modern brides", "Tailored seams and refined finish"));

    @Override
    public PageResponse<ProductListItemVO> listProducts(ProductQuery query) {
        List<Product> filtered = products.stream()
                .filter(product -> query.categoryId() == null || Objects.equals(product.categoryId(), query.categoryId()))
                .filter(product -> query.keyword() == null || query.keyword().isBlank()
                        || containsIgnoreCase(product.name(), query.keyword())
                        || containsIgnoreCase(product.subtitle(), query.keyword()))
                .sorted(sortComparator(query.sortBy(), query.sortOrder()))
                .toList();

        int fromIndex = Math.max(0, (query.page() - 1) * query.pageSize());
        int toIndex = Math.min(filtered.size(), fromIndex + query.pageSize());
        List<ProductListItemVO> list = fromIndex >= filtered.size()
                ? List.of()
                : filtered.subList(fromIndex, toIndex).stream().map(this::toListItem).toList();

        return new PageResponse<>(list, filtered.size(), query.page(), query.pageSize());
    }

    @Override
    public ProductDetailVO getProductDetail(Long id) {
        Product product = findProduct(id);
        return new ProductDetailVO(
                product.id(),
                product.name(),
                product.subtitle(),
                product.categoryId(),
                product.categoryName(),
                product.brandName(),
                product.price(),
                product.originalPrice(),
                product.stock(),
                product.sales(),
                product.mainImage(),
                product.images(),
                product.description(),
                product.detail(),
                List.of(
                        new ProductDetailVO.SkuVO(product.id() * 10 + 1, "Ivory / S", product.stock(), product.price()),
                        new ProductDetailVO.SkuVO(product.id() * 10 + 2, "Ivory / M", product.stock(), product.price())),
                relatedProducts(product));
    }

    @Override
    public List<CategoryVO> listCategories() {
        return categories.stream()
                .map(category -> new CategoryVO(category.id(), category.name(), category.parentId(), category.level(), category.image()))
                .toList();
    }

    @Override
    public List<ProductListItemVO> recommendProducts(RecommendRequest request) {
        int size = request != null && request.size() != null && request.size() > 0 ? request.size() : 4;
        return products.stream()
                .sorted(Comparator.comparingInt(Product::sales).reversed())
                .limit(size)
                .map(this::toListItem)
                .toList();
    }

    private Product findProduct(Long id) {
        return products.stream()
                .filter(product -> Objects.equals(product.id(), id))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCodes.PRODUCT_NOT_FOUND, "Product not found"));
    }

    private ProductListItemVO toListItem(Product product) {
        return new ProductListItemVO(
                product.id(),
                product.name(),
                product.subtitle(),
                product.categoryId(),
                product.categoryName(),
                product.brandName(),
                product.price(),
                product.originalPrice(),
                product.stock(),
                product.sales(),
                product.mainImage());
    }

    private List<ProductDetailVO> relatedProducts(Product product) {
        return products.stream()
                .filter(candidate -> !Objects.equals(candidate.id(), product.id()))
                .filter(candidate -> Objects.equals(candidate.categoryId(), product.categoryId()))
                .limit(3)
                .map(candidate -> new ProductDetailVO(
                        candidate.id(),
                        candidate.name(),
                        candidate.subtitle(),
                        candidate.categoryId(),
                        candidate.categoryName(),
                        candidate.brandName(),
                        candidate.price(),
                        candidate.originalPrice(),
                        candidate.stock(),
                        candidate.sales(),
                        candidate.mainImage(),
                        candidate.images(),
                        candidate.description(),
                        candidate.detail(),
                        List.of(),
                        List.of()))
                .toList();
    }

    private Comparator<Product> sortComparator(String sortBy, String sortOrder) {
        Comparator<Product> comparator = switch (String.valueOf(sortBy).toLowerCase(Locale.ROOT)) {
            case "price" -> Comparator.comparing(Product::price);
            case "created_at", "createdat" -> Comparator.comparing(Product::id);
            default -> Comparator.comparingInt(Product::sales);
        };
        return "asc".equalsIgnoreCase(sortOrder) ? comparator : comparator.reversed();
    }

    private static boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    private static String hero(String code) {
        return "https://images.example.com/" + code + "/hero.jpg";
    }

    private static List<String> images(String code) {
        List<String> images = new ArrayList<>();
        images.add("https://images.example.com/" + code + "/1.jpg");
        images.add("https://images.example.com/" + code + "/2.jpg");
        images.add("https://images.example.com/" + code + "/3.jpg");
        return images;
    }
}
