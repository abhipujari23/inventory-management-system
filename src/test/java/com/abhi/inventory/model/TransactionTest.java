package com.abhi.inventory.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {
    private List<TransactionItem> transactionItems = new ArrayList<TransactionItem>();

    @BeforeEach
    void setup(){
        transactionItems.add(new TransactionItem("P101", "Keyboard", 4, 50, 200));
        transactionItems.add(new TransactionItem("P102", "Mouse", 3, 50, 150));
    }

    @Test
    void shouldRejectNullTransactionId(){
        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(null, transactionItems)
        );
    }

    @ParameterizedTest
    @ValueSource( strings = {"", " ", "   "} )
    void shouldRejectBlankTransactionId(String transactionId){
        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction(transactionId, transactionItems)
        );
    }

    @ParameterizedTest
    @ValueSource( strings = {"123", "Tx123", "123Tx", "Tx123IN", " Tx123", "123Tx "} )
    void shouldAcceptValidTransactionId(String transactionId){
        Transaction transaction = new Transaction(transactionId, transactionItems);

        assertEquals(transactionId, transaction.getTransactionId());
    }

    @Test
    void shouldRejectNullTransactionItems(){
        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction("Tx101", null)
        );
    }

    @Test
    void shouldRejectEmptyListInTransactionItems(){
        transactionItems.clear();
        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction("Tx101", transactionItems)
        );
    }

    @Test
    void shouldRejectNullElementInTransactionItems(){
        transactionItems.add(null);
        assertThrows(
                IllegalArgumentException.class,
                () -> new Transaction("Tx101", transactionItems)
        );
    }

    @Test
    void shouldAcceptImmutableListOfTransactionItems() {
        List<TransactionItem> items = List.of(
                new TransactionItem("P101", "Keyboard", 4, 50, 200)
        );
        assertDoesNotThrow(
                () -> new Transaction("Tx101", items)
        );
    }

}