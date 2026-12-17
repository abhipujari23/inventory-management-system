package com.abhi.inventory.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {


    @ParameterizedTest
    @CsvSource({
            "P101, 0",
            "P101, -1"
    })
    void shouldRejectInvalidPurchaseQuantity(String id, int quantity){
        Cart cart = new Cart();

        assertThrows(
                IllegalArgumentException.class,
                () -> cart.addItem(id, quantity)
        );
        assertTrue(cart.isEmpty());
    }
}