package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.doj0.domain.enums.ProductCategory;
import com.doj0.domain.enums.SortOrder;
import com.doj0.domain.enums.StockMovementType;
import com.doj0.domain.model.Product;
import com.doj0.domain.model.StockMovement;
import com.doj0.dto.input.CreateProductInputDto;
import com.doj0.dto.input.UpdateProductInputDto;
import com.doj0.exception.DuplicateProductException;
import com.doj0.exception.InsufficientStockException;
import com.doj0.exception.ProductNotFoundException;
import com.doj0.repository.ProductRepository;
import com.doj0.repository.StockMovementRepository;
import com.doj0.validation.ProductValidator;

public class ProductServiceTest {

    private static final LocalDateTime BASE_TIME =
        LocalDateTime.of(2025, 1, 1, 12, 0);

    private ProductRepository productRepository;
    private StockMovementRepository movementRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = new ProductRepository();
        movementRepository = new StockMovementRepository();
        StockMovementService stockMovementService =
            new StockMovementService(movementRepository);
        productService = new ProductService(
            productRepository,
            stockMovementService,
            new ProductValidator()
        );
    }

    @Test
    void getAllProducts_shouldReturnProductsSortedByCreatedAtDescending() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME.minusDays(2)
        );
        saveProduct(
            "SKU-2", "Bravo", null, "20.00", 2, 1,
            ProductCategory.ELECTRONICS, BASE_TIME.minusDays(1)
        );

        List<Product> result = productService.getAllProducts();

        assertEquals(List.of("SKU-2", "SKU-1"), orderedSkus(result));
    }

    @Test
    void getAllProducts_shouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(productService.getAllProducts().isEmpty());
    }

    @Test
    void getProductsByCategory_shouldReturnOnlyProductsInCategory() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "20.00", 2, 1,
            ProductCategory.GROCERIES, BASE_TIME
        );
        saveProduct(
            "SKU-3", "Charlie", null, "30.00", 3, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        List<Product> result = productService.getProductsByCategory(
            ProductCategory.ELECTRONICS
        );

        assertEquals(Set.of("SKU-1", "SKU-3"), skus(result));
    }

    @Test
    void getProductsByCategory_shouldReturnEmptyListWhenNoProductsInCategory() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.GROCERIES, BASE_TIME
        );

        assertTrue(
            productService.getProductsByCategory(
                ProductCategory.ELECTRONICS
            ).isEmpty()
        );
    }

    @Test
    void getLowStockProducts_shouldIncludeProductsAtOrBelowThreshold() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 5, 10,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "20.00", 10, 10,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-3", "Charlie", null, "30.00", 11, 10,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        List<Product> result = productService.getLowStockProducts();

        assertEquals(Set.of("SKU-1", "SKU-2"), skus(result));
    }

    @Test
    void getLowStockProducts_shouldExcludeProductsAboveThreshold() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 20, 10,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertTrue(productService.getLowStockProducts().isEmpty());
    }

    @Test
    void getLowStockProducts_shouldReturnEmptyListWhenNoLowStockProducts() {
        assertTrue(productService.getLowStockProducts().isEmpty());
    }

    @Test
    void getOutOfStockProducts_shouldReturnOnlyZeroQuantityProducts() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 0, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "20.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        List<Product> result = productService.getOutOfStockProducts();

        assertEquals(Set.of("SKU-1"), skus(result));
    }

    @Test
    void getOutOfStockProducts_shouldReturnEmptyListWhenNoOutOfStockProducts() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertTrue(productService.getOutOfStockProducts().isEmpty());
    }

    @Test
    void getProductBySku_shouldReturnProductWhenSkuExists() {
        Product saved = saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertSame(saved, productService.getProductBySku("SKU-1"));
    }

    @Test
    void getProductBySku_shouldThrowProductNotFoundExceptionWhenSkuMissing() {
        assertThrows(
            ProductNotFoundException.class,
            () -> productService.getProductBySku("MISSING")
        );
    }

    @ParameterizedTest
    @EnumSource(SortOrder.class)
    void getProductSortedByName_shouldSortByOrder(SortOrder order) {
        saveSortingProducts();

        List<String> expected = order == SortOrder.ASC
            ? List.of("SKU-1", "SKU-3", "SKU-2")
            : List.of("SKU-2", "SKU-3", "SKU-1");

        assertEquals(
            expected,
            orderedSkus(productService.getProductSortedByName(order))
        );
    }

    @Test
    void getProductSortedByName_shouldDefaultToAscendingWhenOrderIsNull() {
        saveSortingProducts();

        assertEquals(
            List.of("SKU-1", "SKU-3", "SKU-2"),
            orderedSkus(productService.getProductSortedByName(null))
        );
    }

    @Test
    void getProductSortedByName_shouldReturnEmptyListWhenNoProducts() {
        assertTrue(productService.getProductSortedByName(SortOrder.ASC).isEmpty());
    }

    @ParameterizedTest
    @EnumSource(SortOrder.class)
    void getProductSortedByPrice_shouldSortByOrder(SortOrder order) {
        saveSortingProducts();

        List<String> expected = order == SortOrder.ASC
            ? List.of("SKU-1", "SKU-3", "SKU-2")
            : List.of("SKU-2", "SKU-3", "SKU-1");

        assertEquals(
            expected,
            orderedSkus(productService.getProductSortedByPrice(order))
        );
    }

    @Test
    void getProductSortedByPrice_shouldDefaultToAscendingWhenOrderIsNull() {
        saveSortingProducts();

        assertEquals(
            List.of("SKU-1", "SKU-3", "SKU-2"),
            orderedSkus(productService.getProductSortedByPrice(null))
        );
    }

    @Test
    void getProductSortedByPrice_shouldReturnEmptyListWhenNoProducts() {
        assertTrue(productService.getProductSortedByPrice(SortOrder.ASC).isEmpty());
    }

    @ParameterizedTest
    @EnumSource(SortOrder.class)
    void getProductSortedByQuantity_shouldSortByOrder(SortOrder order) {
        saveSortingProducts();

        List<String> expected = order == SortOrder.ASC
            ? List.of("SKU-1", "SKU-3", "SKU-2")
            : List.of("SKU-2", "SKU-3", "SKU-1");

        assertEquals(
            expected,
            orderedSkus(productService.getProductSortedByQuantity(order))
        );
    }

    @Test
    void getProductSortedByQuantity_shouldDefaultToAscendingWhenOrderIsNull() {
        saveSortingProducts();

        assertEquals(
            List.of("SKU-1", "SKU-3", "SKU-2"),
            orderedSkus(productService.getProductSortedByQuantity(null))
        );
    }

    @Test
    void getProductSortedByQuantity_shouldReturnEmptyListWhenNoProducts() {
        assertTrue(productService.getProductSortedByQuantity(SortOrder.ASC).isEmpty());
    }

    @ParameterizedTest
    @EnumSource(SortOrder.class)
    void getProductSortedByCreatedAt_shouldSortByOrder(SortOrder order) {
        saveSortingProducts();

        List<String> expected = order == SortOrder.ASC
            ? List.of("SKU-1", "SKU-3", "SKU-2")
            : List.of("SKU-2", "SKU-3", "SKU-1");

        assertEquals(
            expected,
            orderedSkus(productService.getProductSortedByCreatedAt(order))
        );
    }

    @Test
    void getProductSortedByCreatedAt_shouldDefaultToAscendingWhenOrderIsNull() {
        saveSortingProducts();

        assertEquals(
            List.of("SKU-1", "SKU-3", "SKU-2"),
            orderedSkus(productService.getProductSortedByCreatedAt(null))
        );
    }

    @Test
    void getProductSortedByCreatedAt_shouldReturnEmptyListWhenNoProducts() {
        assertTrue(productService.getProductSortedByCreatedAt(SortOrder.ASC).isEmpty());
    }

    @Test
    void createProduct_shouldCreateProductWithGeneratedSku() {
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        Product product = getRequiredProduct("WIDG-");

        assertEquals("Widget", product.getName());
    }

    @Test
    void createProduct_shouldTrimName() {
        productService.createProduct(
            createDto("  Widget  ", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        assertEquals("Widget", getRequiredProduct("WIDG-").getName());
    }

    @Test
    void createProduct_shouldTrimDescription() {
        productService.createProduct(
            createDto(
                "Widget",
                "  Nice product  ",
                "10.00",
                1,
                1,
                ProductCategory.ELECTRONICS
            )
        );

        assertEquals(
            "Nice product",
            getRequiredProduct("WIDG-").getDescription()
        );
    }

    @Test
    void createProduct_shouldStoreNullDescriptionWhenDescriptionIsNull() {
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        assertNull(getRequiredProduct("WIDG-").getDescription());
    }

    @Test
    void createProduct_shouldStoreNullDescriptionWhenDescriptionIsBlank() {
        productService.createProduct(
            createDto("Widget", "   ", "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        assertNull(getRequiredProduct("WIDG-").getDescription());
    }

    @Test
    void createProduct_shouldSetCreatedAtAndLeaveUpdatedAtNull() {
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        Product product = getRequiredProduct("WIDG-");

        assertNotNull(product.getCreatedAt());
        assertNull(product.getUpdatedAt());
    }

    @Test
    void createProduct_shouldPersistProductInRepository() {
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        assertTrue(productRepository.findProductBySku("WIDG-").isPresent());
    }

    @Test
    void createProduct_shouldThrowDuplicateProductExceptionWhenNameAndCategoryExist() {
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        assertThrows(
            DuplicateProductException.class,
            () -> productService.createProduct(
                createDto(
                    "Widget",
                    null,
                    "20.00",
                    2,
                    2,
                    ProductCategory.ELECTRONICS
                )
            )
        );
    }

    @Test
    void createProduct_shouldDetectDuplicateAfterTrimmingName() {
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        assertThrows(
            DuplicateProductException.class,
            () -> productService.createProduct(
                createDto(
                    "  Widget  ",
                    null,
                    "20.00",
                    2,
                    2,
                    ProductCategory.ELECTRONICS
                )
            )
        );
    }

    @Test
    void createProduct_shouldAllowSameNameInDifferentCategory() {
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );
        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.GROCERIES)
        );

        assertEquals(
            ProductCategory.ELECTRONICS,
            getRequiredProduct("WIDG-").getCategory()
        );
        assertEquals(
            ProductCategory.GROCERIES,
            getRequiredProduct("WIDG--01").getCategory()
        );
    }

    @Test
    void createProduct_shouldGenerateSuffixWhenBaseSkuExists() {
        saveProduct(
            "WIDG-", "Existing", null, "1.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        productService.createProduct(
            createDto("Widget", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
        );

        assertTrue(productRepository.findProductBySku("WIDG--01").isPresent());
    }

    @Test
    void createProduct_shouldThrowIllegalArgumentExceptionWhenNameIsNull() {
        assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(
                createDto(null, null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
            )
        );
    }

    @Test
    void createProduct_shouldThrowIllegalArgumentExceptionWhenNameIsBlank() {
        assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(
                createDto("   ", null, "10.00", 1, 1, ProductCategory.ELECTRONICS)
            )
        );
    }

    @Test
    void createProduct_shouldThrowIllegalArgumentExceptionWhenPriceIsNegative() {
        assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(
                createDto("Widget", null, "-1.00", 1, 1, ProductCategory.ELECTRONICS)
            )
        );
    }

    @Test
    void createProduct_shouldThrowIllegalArgumentExceptionWhenQuantityIsNegative() {
        assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(
                createDto("Widget", null, "10.00", -1, 1, ProductCategory.ELECTRONICS)
            )
        );
    }

    @Test
    void createProduct_shouldThrowIllegalArgumentExceptionWhenReorderThresholdIsNegative() {
        assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(
                createDto("Widget", null, "10.00", 1, -1, ProductCategory.ELECTRONICS)
            )
        );
    }

    @Test
    void createProduct_shouldThrowIllegalArgumentExceptionWhenCategoryIsNull() {
        assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(
                createDto("Widget", null, "10.00", 1, 1, null)
            )
        );
    }

    @Test
    void updateProduct_shouldUpdateNameOnlyWithoutChangingOtherFields() {
        saveProduct(
            "SKU-1", "Alpha", "Old description", "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setName("  New Name  ");

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals("New Name", updated.getName());
        assertEquals("Old description", updated.getDescription());
        assertEquals(0, updated.getPrice().compareTo(new BigDecimal("10.00")));
        assertEquals(10, updated.getQuantity());
        assertEquals(3, updated.getReorderThreshold());
        assertEquals(ProductCategory.ELECTRONICS, updated.getCategory());
        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void updateProduct_shouldUpdateDescription() {
        saveProduct(
            "SKU-1", "Alpha", "Old description", "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setDescription("New description");

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals("New description", updated.getDescription());
    }

    @Test
    void updateProduct_shouldUpdatePrice() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setPrice(new BigDecimal("12.50"));

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals(0, updated.getPrice().compareTo(new BigDecimal("12.50")));
    }

    @Test
    void updateProduct_shouldUpdateReorderThreshold() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setReorderThreshold(7);

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals(7, updated.getReorderThreshold());
    }

    @Test
    void updateProduct_shouldUpdateCategory() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setCategory(ProductCategory.GROCERIES);

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals(ProductCategory.GROCERIES, updated.getCategory());
    }

    @Test
    void updateProduct_shouldTrimUpdatedName() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setName("  Beta  ");

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals("Beta", updated.getName());
    }

    @Test
    void updateProduct_shouldSetUpdatedAt() {
        Product product = saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        assertNull(product.getUpdatedAt());
        UpdateProductInputDto dto = updateDto();
        dto.setPrice(new BigDecimal("11.00"));

        Product updated = productService.updateProduct("SKU-1", dto);

        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void updateProduct_shouldThrowProductNotFoundExceptionWhenSkuMissing() {
        UpdateProductInputDto dto = updateDto();
        dto.setName("Beta");

        assertThrows(
            ProductNotFoundException.class,
            () -> productService.updateProduct("MISSING", dto)
        );
    }

    @Test
    void updateProduct_shouldThrowIllegalArgumentExceptionWhenNoFieldsProvided() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> productService.updateProduct("SKU-1", updateDto())
        );
    }

    @Test
    void updateProduct_shouldThrowIllegalArgumentExceptionWhenDescriptionIsBlank() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setDescription("   ");

        assertThrows(
            IllegalArgumentException.class,
            () -> productService.updateProduct("SKU-1", dto)
        );
    }

    @Test
    void updateProduct_shouldThrowDuplicateProductExceptionWhenUpdatingToExistingNameAndCategory() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Beta", null, "20.00", 20, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setName("Alpha");
        dto.setCategory(ProductCategory.ELECTRONICS);

        assertThrows(
            DuplicateProductException.class,
            () -> productService.updateProduct("SKU-2", dto)
        );
    }

    @Test
    void updateProduct_shouldNotThrowDuplicateExceptionForSameProduct() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setName("Alpha");
        dto.setCategory(ProductCategory.ELECTRONICS);

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals("Alpha", updated.getName());
    }

    @Test
    void updateProduct_shouldCreateStockInMovementWithDeltaWhenQuantityIncreases() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setQuantity(15);

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals(15, updated.getQuantity());
        StockMovement movement = onlyMovement();
        assertEquals("SKU-1", movement.getProductSku());
        assertEquals(StockMovementType.STOCK_IN, movement.getType());
        assertEquals(5, movement.getQuantity());
    }

    @Test
    void updateProduct_shouldCreateStockOutMovementWithDeltaWhenQuantityDecreases() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setQuantity(5);

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals(5, updated.getQuantity());
        StockMovement movement = onlyMovement();
        assertEquals("SKU-1", movement.getProductSku());
        assertEquals(StockMovementType.STOCK_OUT, movement.getType());
        assertEquals(5, movement.getQuantity());
    }

    @Test
    void updateProduct_shouldNotCreateMovementWhenQuantityUnchanged() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        UpdateProductInputDto dto = updateDto();
        dto.setQuantity(10);

        Product updated = productService.updateProduct("SKU-1", dto);

        assertEquals(10, updated.getQuantity());
        assertTrue(movementRepository.getAllMovements().isEmpty());
    }

    @Test
    void addProductQuantity_shouldIncreaseQuantityAndSave() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        Product updated = productService.addProductQuantity("SKU-1", 5);

        assertEquals(15, updated.getQuantity());
        assertEquals(15, getRequiredProduct("SKU-1").getQuantity());
    }

    @Test
    void addProductQuantity_shouldCreateStockInMovementWithDelta() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        productService.addProductQuantity("SKU-1", 5);

        StockMovement movement = onlyMovement();
        assertEquals("SKU-1", movement.getProductSku());
        assertEquals(StockMovementType.STOCK_IN, movement.getType());
        assertEquals(5, movement.getQuantity());
    }

    @Test
    void addProductQuantity_shouldThrowProductNotFoundExceptionWhenSkuMissing() {
        assertThrows(
            ProductNotFoundException.class,
            () -> productService.addProductQuantity("MISSING", 5)
        );
    }

    @Test
    void addProductQuantity_shouldThrowIllegalArgumentExceptionWhenQuantityIsNegative() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> productService.addProductQuantity("SKU-1", -1)
        );
    }

    @Test
    void addProductQuantity_shouldAllowZeroQuantityWithoutChangingStock() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        Product updated = productService.addProductQuantity("SKU-1", 0);

        assertEquals(10, updated.getQuantity());
    }

    @Test
    void reduceProductQuantity_shouldDecreaseQuantityAndSave() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        Product updated = productService.reduceProductQuantity("SKU-1", 4);

        assertEquals(6, updated.getQuantity());
        assertEquals(6, getRequiredProduct("SKU-1").getQuantity());
    }

    @Test
    void reduceProductQuantity_shouldCreateStockOutMovementWithDelta() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        productService.reduceProductQuantity("SKU-1", 4);

        StockMovement movement = onlyMovement();
        assertEquals("SKU-1", movement.getProductSku());
        assertEquals(StockMovementType.STOCK_OUT, movement.getType());
        assertEquals(4, movement.getQuantity());
    }

    @Test
    void reduceProductQuantity_shouldThrowProductNotFoundExceptionWhenSkuMissing() {
        assertThrows(
            ProductNotFoundException.class,
            () -> productService.reduceProductQuantity("MISSING", 4)
        );
    }

    @Test
    void reduceProductQuantity_shouldThrowIllegalArgumentExceptionWhenQuantityIsNegative() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 10, 3,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> productService.reduceProductQuantity("SKU-1", -1)
        );
    }

    @Test
    void reduceProductQuantity_shouldThrowInsufficientStockExceptionWhenQuantityExceedsStock() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 3, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertThrows(
            InsufficientStockException.class,
            () -> productService.reduceProductQuantity("SKU-1", 4)
        );
        assertEquals(3, getRequiredProduct("SKU-1").getQuantity());
        assertTrue(movementRepository.getAllMovements().isEmpty());
    }

    @Test
    void reduceProductQuantity_shouldAllowReducingToZero() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 5, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        Product updated = productService.reduceProductQuantity("SKU-1", 5);

        assertEquals(0, updated.getQuantity());
        assertEquals(5, onlyMovement().getQuantity());
    }

    @Test
    void deleteProduct_shouldRemoveExistingProduct() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        productService.deleteProduct("SKU-1");

        assertTrue(productRepository.findProductBySku("SKU-1").isEmpty());
    }

    @Test
    void deleteProduct_shouldThrowProductNotFoundExceptionWhenSkuMissing() {
        assertThrows(
            ProductNotFoundException.class,
            () -> productService.deleteProduct("MISSING")
        );
    }

    @Test
    void getTotalInventoryValue_shouldReturnZeroWhenNoProducts() {
        assertEquals(
            0,
            productService.getTotalInventoryValue().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void getTotalInventoryValue_shouldSumPriceTimesQuantity() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.50", 2, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "5.00", 3, 1,
            ProductCategory.GROCERIES, BASE_TIME
        );

        assertEquals(
            0,
            productService.getTotalInventoryValue()
                .compareTo(new BigDecimal("36.00"))
        );
    }

    @Test
    void getProductCount_shouldReturnProductCount() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "20.00", 1, 1,
            ProductCategory.GROCERIES, BASE_TIME
        );

        assertEquals(2, productService.getProductCount());
    }

    @Test
    void getProductCount_shouldReturnZeroWhenEmpty() {
        assertEquals(0, productService.getProductCount());
    }

    @Test
    void getTotalStockQuantity_shouldSumAllQuantities() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 5, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "20.00", 7, 1,
            ProductCategory.GROCERIES, BASE_TIME
        );

        assertEquals(12, productService.getTotalStockQuantity());
    }

    @Test
    void getTotalStockQuantity_shouldReturnZeroWhenEmpty() {
        assertEquals(0, productService.getTotalStockQuantity());
    }

    @Test
    void getProductCountByCategory_shouldGroupCountsByCategory() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "20.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-3", "Charlie", null, "30.00", 1, 1,
            ProductCategory.GROCERIES, BASE_TIME
        );

        Map<ProductCategory, Long> result =
            productService.getProductCountByCategory();

        assertEquals(
            Map.of(
                ProductCategory.ELECTRONICS, 2L,
                ProductCategory.GROCERIES, 1L
            ),
            result
        );
    }

    @Test
    void getProductCountByCategory_shouldReturnEmptyMapWhenNoProducts() {
        assertTrue(productService.getProductCountByCategory().isEmpty());
    }

    @Test
    void getInventoryValueByCategory_shouldGroupInventoryValuesByCategory() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 2, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Bravo", null, "5.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-3", "Charlie", null, "3.00", 2, 1,
            ProductCategory.GROCERIES, BASE_TIME
        );

        Map<ProductCategory, BigDecimal> result =
            productService.getInventoryValueByCategory();

        assertEquals(2, result.size());
        assertEquals(
            0,
            result.get(ProductCategory.ELECTRONICS)
                .compareTo(new BigDecimal("25.00"))
        );
        assertEquals(
            0,
            result.get(ProductCategory.GROCERIES)
                .compareTo(new BigDecimal("6.00"))
        );
    }

    @Test
    void getInventoryValueByCategory_shouldReturnEmptyMapWhenNoProducts() {
        assertTrue(productService.getInventoryValueByCategory().isEmpty());
    }

    @Test
    void generateProductSku_shouldGenerateSkuFromName() {
        assertEquals(
            "WIRE-MOUS-",
            productService.generateProductSku("Wireless Mouse")
        );
    }

    @Test
    void generateProductSku_shouldHandleExtraWhitespace() {
        assertEquals(
            "WIRE-MOUS-",
            productService.generateProductSku("  Wireless   Mouse  ")
        );
    }

    @Test
    void generateProductSku_shouldAppendSuffixWhenBaseSkuExists() {
        saveProduct(
            "WIDG-", "Existing", null, "1.00", 1, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );

        assertEquals("WIDG--01", productService.generateProductSku("Widget"));
    }

    private void saveSortingProducts() {
        saveProduct(
            "SKU-1", "Alpha", null, "10.00", 5, 1,
            ProductCategory.ELECTRONICS, BASE_TIME
        );
        saveProduct(
            "SKU-2", "Charlie", null, "30.00", 15, 1,
            ProductCategory.ELECTRONICS, BASE_TIME.plusDays(2)
        );
        saveProduct(
            "SKU-3", "Bravo", null, "20.00", 10, 1,
            ProductCategory.ELECTRONICS, BASE_TIME.plusDays(1)
        );
    }

    private Product saveProduct(
        String sku,
        String name,
        String description,
        String price,
        int quantity,
        int reorderThreshold,
        ProductCategory category,
        LocalDateTime createdAt
    ) {
        Product product = new Product(
            sku,
            name,
            description,
            new BigDecimal(price),
            quantity,
            reorderThreshold,
            category,
            createdAt,
            null
        );
        productRepository.save(product);
        return product;
    }

    private CreateProductInputDto createDto(
        String name,
        String description,
        String price,
        int quantity,
        int reorderThreshold,
        ProductCategory category
    ) {
        return new CreateProductInputDto(
            name,
            description,
            new BigDecimal(price),
            quantity,
            reorderThreshold,
            category
        );
    }

    private UpdateProductInputDto updateDto() {
        return new UpdateProductInputDto();
    }

    private Product getRequiredProduct(String sku) {
        return productRepository.findProductBySku(sku).orElseThrow();
    }

    private Set<String> skus(List<Product> products) {
        return Set.copyOf(
            products.stream().map(Product::getSku).toList()
        );
    }

    private List<String> orderedSkus(List<Product> products) {
        return products.stream().map(Product::getSku).toList();
    }

    private StockMovement onlyMovement() {
        List<StockMovement> movements = movementRepository.getAllMovements();
        assertEquals(1, movements.size());
        return movements.get(0);
    }
}
