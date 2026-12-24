package com.abhi.inventory.service;

import com.abhi.inventory.model.Cart;
import com.abhi.inventory.model.Product;
import com.abhi.inventory.model.ProductStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.io.IOException;
import persistence.ProductRepository;

class ProductServiceTest {
    @TempDir
    Path tempDir;

    private ProductService productService;

    @BeforeEach
    void setUp() throws IOException{
        ProductRepository repository = new ProductRepository(
                tempDir.resolve("productCatalog.csv")
        );
        productService = new ProductService(repository);
        productService.insertProduct("P101", "Mouse", "Electronic Mouse", "Electronics", 25.40, 5, 1);
        productService.insertProduct("P102", "Keyboard", "Mechanical Keyboard", "Electronics", 30.50, 20, 5);
        productService.insertProduct("P103", "Monitor", "144Hz Monitor", "Electronics", 144.50, 100, 50);
    }

    @Test
    void shouldRejectDuplicateProductInsertion(){
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.insertProduct("P101", "Keyboard", "Keyboard", "Electronics", 10, 10, 4)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "P101, 10",
            "P101, 1",
            "P101, 0"
    })
    void shouldAcceptValidStockUpdate(String id, int quantity){
        productService.updateStock(id, quantity);
        assertEquals(quantity, productService.searchProductById(id).getQuantity());
    }

    @ParameterizedTest
    @CsvSource({
            "P101, -1",
            "NON_EXISTENT_ID, 1"
    })
    void shouldRejectInvalidStockUpdate(String id, int quantity){
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateStock(id, quantity)
        );
    }

    @Test
    void shouldShowAllProducts(){
        Map<String, Product> result = productService.viewAllProducts();

        assertFalse(result.isEmpty());
        assertEquals(3, result.size());

    }

    @Test
    void shouldToggleProductStatus(){
        productService.toggleProductStatus("P101");
        assertNotEquals(ProductStatus.ACTIVE, productService.searchProductById("P101").getStatus());

        productService.toggleProductStatus("P101");
        assertNotEquals(ProductStatus.INACTIVE, productService.searchProductById("P101").getStatus());

    }

    @ParameterizedTest
    @CsvSource({
            "ACTIVE, 2",
            "INACTIVE, 1"
    })
    void shouldShowFilteredProducts(String status, int expected){
        ProductStatus selectedStatus = ProductStatus.valueOf(status);
        productService.toggleProductStatus("P102");

        Map<String, Product> result = productService.filterProducts(selectedStatus);

        assertEquals(expected, result.size());
    }

    @ParameterizedTest
    @CsvSource({
            "P101, 10",
            "P102, 100"
    })
    void shouldRejectOverStockPurchase(String id, int quantity){
        int initialQuantity = productService.searchProductById(id).getQuantity();
        Cart item = new Cart();
        item.addItem(id, quantity);
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.checkoutProducts(item)
        );
        assertEquals(initialQuantity, productService.searchProductById(id).getQuantity());
    }

    @ParameterizedTest
    @CsvSource({
            "P101, 2",
            "P101, 5"
    })
    void shouldAcceptValidProductId(String id, int quantity){
        int initialQuantity = productService.searchProductById(id).getQuantity();
        double initialPrice = productService.searchProductById(id).getPrice();
        Cart item = new Cart();
        item.addItem(id, quantity);
        Map<String, Double> result = productService.checkoutProducts(item);
        assertTrue(result.containsKey(id));
        assertEquals(quantity * initialPrice, result.get(id));
        assertEquals(initialQuantity - quantity, productService.searchProductById(id).getQuantity());
    }

    @ParameterizedTest
    @CsvSource({
            "NON_EXISTENT_ID, 1",
            "ANOTHER_NON_EXISTENT_ID, 10"
    })
    void shouldRejectInvalidProductId(String id, int quantity){
        Cart item = new Cart();
        item.addItem(id, quantity);
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.checkoutProducts(item)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "Keyboard",
            "KEYBOARD",
            "keyboard",
            "Key",
            "Mouse",
            "Mou",
            "Mon",
            "Monitor",
            "NITOR"
    })
    void shouldAcceptValidProductName(String searchTerm){
        ArrayList<Product> resultList = productService.searchProductByName(searchTerm);

        assertFalse(resultList.isEmpty());
        assertEquals(1, resultList.size());
        String normalizedResultProductName = resultList.getFirst().getName().toLowerCase(Locale.ROOT);
        assertTrue(normalizedResultProductName.contains(searchTerm.toLowerCase(Locale.ROOT)));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                    "Potato",
                    "data",
                    "123",
            }
    )
    void shouldReturnEmptyListWhenNoProductMatches(String searchTerm){
        ArrayList<Product> resultList = productService.searchProductByName(searchTerm);

        assertEquals(0, resultList.size());
    }

    @Test
    void shouldRejectNullProductName(){
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.searchProductByName(null)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "P101, 1, P102, 1",
            "P101, 2, P102, 2",
            "P101, 3, P102, 1"
    })
    void shouldAcceptMultiProductCheckout(
            String productId1, int quantity1,
            String productId2, int quantity2) {

        Product product1 = productService.searchProductById(productId1);
        Product product2 = productService.searchProductById(productId2);

        int initialQuantity1 = product1.getQuantity();
        int initialQuantity2 = product2.getQuantity();

        double initialPrice1 = product1.getPrice();
        double initialPrice2 = product2.getPrice();

        Cart items = new Cart();
        items.addItem(productId1, quantity1);
        items.addItem(productId2, quantity2);

        Map<String, Double> result = productService.checkoutProducts(items);

        Product result1 = productService.searchProductById(productId1);
        Product result2 = productService.searchProductById(productId2);

        assertEquals(2, result.size());

        assertTrue(result.containsKey(productId1));
        assertTrue(result.containsKey(productId2));

        assertEquals(initialQuantity1 - quantity1, result1.getQuantity());
        assertEquals(initialQuantity2 - quantity2, result2.getQuantity());

        assertEquals(initialPrice1, result1.getPrice());
        assertEquals(initialPrice2, result2.getPrice());

        assertEquals(initialPrice1 * quantity1, result.get(productId1), 0.000001);
        assertEquals(initialPrice2 * quantity2, result.get(productId2), 0.000001);
    }

    @Test
    void shouldReturnEmptyMapWhenAllItemsAboveThreshold(){
        Map<String, Product> result = productService.viewLowStockItems();

        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "50, 50, 10, 10",
            "5, 5, 9, 9",
            "1, 1, 2, 2"
    })
    void shouldReturnItemsExactlyAtTheThreshold(
            int quantity1, int quantityThreshold1,
            int quantity2, int quantityThreshold2){
        productService.insertProduct("P104", "16 GB DDR5 RAM", "High Speed latest variant", "Electronics", 1000, quantity1, quantityThreshold1);
        productService.insertProduct("P105", "UPS", "Uninterrupted Power Supply for 5 hours", "Electronics", 430, quantity2, quantityThreshold2);

        Map<String, Product> result = productService.viewLowStockItems();

        assertEquals(2, result.size());
        assertEquals(quantity1, result.get("P104").getQuantity());
    }

    @ParameterizedTest
    @CsvSource({
            "49, 50, 9, 10",
            "1, 5, 6, 9",
            "1, 2, 2, 3"
    })
    void shouldReturnItemsBelowThreshold(
            int quantity1, int quantityThreshold1,
            int quantity2, int quantityThreshold2){
        productService.insertProduct("P104", "16 GB DDR5 RAM", "High Speed latest variant", "Electronics", 1000, quantity1, quantityThreshold1);
        productService.insertProduct("P105", "UPS", "Uninterrupted Power Supply for 5 hours", "Electronics", 430, quantity2, quantityThreshold2);

        Map<String, Product> result = productService.viewLowStockItems();

        assertEquals(2, result.size());
        assertEquals(quantity1, result.get("P104").getQuantity());
    }

    @ParameterizedTest
    @CsvSource({
            "0, 2, 2, 10",
            "1, 1, 0, 1"

    })
    void shouldNotIncludeOutOfStockItems(
            int quantity1, int quantityThreshold1,
            int quantity2, int quantityThreshold2){
        productService.insertProduct("P104", "16 GB DDR5 RAM", "High Speed latest variant", "Electronics", 1000, quantity1, quantityThreshold1);
        productService.insertProduct("P105", "UPS", "Uninterrupted Power Supply for 5 hours", "Electronics", 430, quantity2, quantityThreshold2);

        Map<String, Product> result = productService.viewLowStockItems();

        assertEquals(1, result.size());

    }

    @ParameterizedTest
    @CsvSource({
            "0, 50, 0, 10",
            "0, 2, 0, 3"
    })
    void shouldReturnItemsOutOfStock(
            int quantity1, int quantityThreshold1,
            int quantity2, int quantityThreshold2){
        productService.insertProduct("P104", "16 GB DDR5 RAM", "High Speed latest variant", "Electronics", 1000, quantity1, quantityThreshold1);
        productService.insertProduct("P105", "UPS", "Uninterrupted Power Supply for 5 hours", "Electronics", 430, quantity2, quantityThreshold2);

        Map<String, Product> result = productService.viewOutOfStockItems();

        assertEquals(2, result.size());
        assertEquals(quantity1, result.get("P104").getQuantity());
        assertEquals(quantity2, result.get("P105").getQuantity());
    }

    @Test
    void shouldReturnDefensiveCopiesOfOutOfStockItems(){
        productService.insertProduct("P104", "16 GB DDR5 RAM", "High Speed latest variant", "Electronics", 1000, 0, 10);
        productService.insertProduct("P105", "UPS", "Uninterrupted Power Supply for 5 hours", "Electronics", 430, 1, 10);

        Map<String, Product> result = productService.viewOutOfStockItems();

        result.get("P104").setQuantity(10);
        assertEquals(0, productService.searchProductById("P104").getQuantity());
        assertEquals(10, result.get("P104").getQuantity());
    }

    @Test
    void shouldReturnDefensiveCopiesOfLowStockItems(){
        productService.insertProduct("P104", "16 GB DDR5 RAM", "High Speed latest variant", "Electronics", 1000, 11, 10);
        productService.insertProduct("P105", "UPS", "Uninterrupted Power Supply for 5 hours", "Electronics", 430, 1, 10);

        Map<String, Product> result = productService.viewLowStockItems();

        result.get("P105").setQuantity(10);
        assertEquals(1, productService.searchProductById("P105").getQuantity());
        assertEquals(10, result.get("P105").getQuantity());
    }

}