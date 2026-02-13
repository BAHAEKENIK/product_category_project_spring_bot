package com.shopapi.repository;

import com.shopapi.domain.model.Category;
import com.shopapi.domain.model.Product;
import com.shopapi.domain.repository.CategoryRepository;
import com.shopapi.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(TestJpaConfig.class)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category electronics;
    private Category books;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();

        electronics = new Category();
        electronics.setName("Electronics");
        electronics.setDescription("Electronic items");
        electronics = categoryRepository.save(electronics);

        books = new Category();
        books.setName("Books");
        books.setDescription("Book collection");
        books = categoryRepository.save(books);

        productRepository.save(product("Headphones", "HP-100", new BigDecimal("199.99"), 10, true, electronics));
        productRepository.save(product("Keyboard", "KB-200", new BigDecimal("79.00"), 40, true, electronics));
        productRepository.save(product("Spring In Action", "BK-300", new BigDecimal("49.00"), 15, false, books));
    }

    @Test
    void shouldFilterByKeywordNameOrSku() {
        Specification<Product> keywordSpec = keyword("hp");

        List<Product> results = productRepository.findAll(keywordSpec);

        assertThat(results)
                .hasSize(1)
                .extracting(Product::getSku)
                .containsExactly("HP-100");
    }

    @Test
    void shouldFilterByCategoryPriceAndActive() {
        Specification<Product> spec = Specification
                .where(byCategory(electronics.getId()))
                .and(minPrice(new BigDecimal("50.00")))
                .and(maxPrice(new BigDecimal("200.00")))
                .and(byActive(true));

        List<Product> results = productRepository.findAll(spec);

        assertThat(results)
                .hasSize(2)
                .extracting(Product::getName)
                .containsExactlyInAnyOrder("Headphones", "Keyboard");
    }

    private Product product(String name, String sku, BigDecimal price, int quantity, boolean active, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(name + " description");
        product.setSku(sku);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setActive(active);
        product.setCategory(category);
        return product;
    }

    private Specification<Product> keyword(String keyword) {
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"),
                cb.like(cb.lower(root.get("sku")), "%" + keyword.toLowerCase() + "%")
        );
    }

    private Specification<Product> byCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    private Specification<Product> minPrice(BigDecimal minPrice) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    private Specification<Product> maxPrice(BigDecimal maxPrice) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    private Specification<Product> byActive(Boolean active) {
        return (root, query, cb) -> cb.equal(root.get("active"), active);
    }
}
