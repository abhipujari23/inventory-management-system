package com.abhi.inventory.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product("P101", "Mouse", "Electronic Mouse", "Electronics", 25.40, 5, 1);
    }

    @Test
    void shouldReduceQuantityAfterPurchase(){
        product.updatePurchasedQuantity(3);

        assertEquals(2, product.getQuantity());
    }

    @Test
    void shouldToggleProductAvailability(){
        assertEquals(ProductStatus.ACTIVE, product.getStatus());

        product.toggleStatus();

        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void shouldRejectInvalidProductPricing(){
        assertThrows(
                IllegalArgumentException.class,
                () -> product.setPrice(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> product.setPrice(-10)
        );

        product.setPrice(10);
        assertEquals(10.00, product.getPrice());
    }

    @ParameterizedTest
    @ValueSource(ints = {-10, -1, 0, 6, 10})
    void shouldRejectInvalidProductAvailability(int quantity){
        assertThrows(
                IllegalArgumentException.class,
                () -> product.checkProductAvailability(quantity)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 6, 10})
    void shouldRejectInvalidPurchaseQuantity(int quantity){
        int availableQuantity = product.getQuantity();
        assertThrows(
                IllegalArgumentException.class,
                () -> product.updatePurchasedQuantity(quantity)
        );
        assertEquals(availableQuantity, product.getQuantity());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 5})
    void shouldAcceptValidPurchaseQuantity(int quantity){
        int availableQuantity = product.getQuantity();
        product.updatePurchasedQuantity(quantity);
        assertEquals(availableQuantity - quantity, product.getQuantity());
    }

    @ParameterizedTest
    @ValueSource(ints = {-10, -1, 0})
    void shouldRejectInvalidThresholdUpdate(int quantity){
        int quantityThreshold = product.getQtyThreshold();

        assertThrows(
                IllegalArgumentException.class,
                () -> product.setQtyThreshold(quantity)
        );
        assertEquals(quantityThreshold, product.getQtyThreshold());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10})
    void shouldAcceptValidThresholdUpdate(int quantity){

        product.setQtyThreshold(quantity);
        assertEquals(quantity, product.getQtyThreshold());
    }
}