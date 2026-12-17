package com.abhi.inventory.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionItemTest {

    @ParameterizedTest
    @ValueSource(strings = { "", " ", "   " })
    void shouldRejectBlankProductId(String id){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem(id, "Mouse", 4, 50, 200)
        );
    }

    @Test
    void shouldRejectNullProductId(){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem(null, "Mouse", 4, 50, 200)
        );
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "ID1",
                "1",
                "1011",
                "T101",
                "101TX"
        })
    void shouldAcceptValidProductId(String id){
        TransactionItem item = new TransactionItem(id, "Mouse", 4, 50, 200);

        assertEquals(id, item.getId());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " ", "   " })
    void shouldRejectBlankProductName(String name){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", name, 4, 50, 200)
        );
    }

    @Test
    void shouldRejectNullProductName(){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", null, 4, 50, 200)
        );
    }

    @ParameterizedTest
    @ValueSource( strings = { "Keyboard", " Keyboard", "Keyboard ", "Keyboard 13", "Mechanical Keyboard" })
    void shouldAcceptValidProductName(String name){
        TransactionItem item = new TransactionItem("Tx101", name, 4, 50, 200);

        assertEquals(name, item.getName());
    }

    @ParameterizedTest
    @ValueSource( doubles = { -10.00, -1.00, 0} )
    void shouldRejectNegativeAndZeroSellingPrice(double price){

        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", 4, price, 200)
        );
    }

    @ParameterizedTest
    @ValueSource( doubles = {0.1, 1, 1.2, 5, 10.0} )
    void shouldAcceptValidSellingPrice(double price){
        TransactionItem item = new TransactionItem("Tx101", "Keyboard", 4, price, 4 * price);

        assertEquals(price, item.getPrice());
    }

    @ParameterizedTest
    @ValueSource( ints = { -10, -1, 0} )
    void shouldRejectNegativeAndZeroQuantity(int quantity){

        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", quantity, 50, quantity * 50)
        );
    }

    @ParameterizedTest
    @ValueSource( ints = {1,  5, 10} )
    void shouldAcceptValidSellingQuantity(int quantity){
        TransactionItem item = new TransactionItem("Tx101", "Keyboard", quantity, 50, quantity * 50);

        assertEquals(quantity, item.getQuantity());
    }

    @Test
    void shouldRejectNegativeSubTotal(){

        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", 4, 50, -200)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "7, 25.75, 200",
            "4, 50.00, 201"
    })
    void shouldRejectSubTotalGreaterThanExpected(int quantity, double price, double total){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", quantity, price, total)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "7, 25.75, 150",
            "4, 50.00, 199"
    })
    void shouldRejectSubTotalLessThanExpected(int quantity, double price, double total){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", quantity, price, total)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "7, 25.75, 0",
            "4, 50.00, 0"
    })
    void shouldRejectZeroSubTotal(int quantity, double price, double total){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", quantity, price, total)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "7, 25.75, NaN",
            "4, 50.00, NaN"
    })
    void shouldRejectNaN(int quantity, double price, double total){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", quantity, price, total)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "7, 25.75, Infinity",
            "4, 50.00, Infinity"
    })
    void shouldRejectInfinity(int quantity, double price, double total){
        assertThrows(
                IllegalArgumentException.class,
                () -> new TransactionItem("Tx101", "Keyboard", quantity, price, total)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "3, 0.1, 0.3",
            "4, 12.98, 51.92"
    })
    void shouldHaveFloatingPointPrecision(int quantity, double price, double subTotal){
        TransactionItem item = new TransactionItem("Tx101", "Keyboard", quantity, price, subTotal);

        assertEquals(BigDecimal.valueOf(subTotal), item.getSubTotal());
    }

    @ParameterizedTest
    @CsvSource({
            "7, 25.75, 180.25",
            "4, 50.00, 200"
    })
    void shouldAcceptValidSubTotal(int quantity, double price, double subTotal){
        TransactionItem item = new TransactionItem("Tx101", "Keyboard", quantity, price, subTotal);

        assertEquals(BigDecimal.valueOf(subTotal), item.getSubTotal());
    }


}