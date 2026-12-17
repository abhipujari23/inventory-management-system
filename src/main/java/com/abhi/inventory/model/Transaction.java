package com.abhi.inventory.model;

import java.time.Instant;
import java.util.*;

public final class Transaction {
    private final String transactionId;
    private final Instant transactionDate;
    private final List<TransactionItem> transactionItems;

    public Transaction(String transactionId, List<TransactionItem> transactionItems){
        this.transactionId = validateTransactionId(transactionId);
        this.transactionDate = Instant.now();
        this.transactionItems = List.copyOf(validateTransactionItems(transactionItems));
    }

    private String validateTransactionId(String transactionId){
        if(transactionId == null){
            throw new IllegalArgumentException(
                    "Transaction Id cannot be Null."
            );
        }
        if(transactionId.isBlank()){
            throw new IllegalArgumentException(
                    "Blank Transaction Id not Allowed"
            );
        }
        return transactionId;
    }

    private List<TransactionItem> validateTransactionItems(List<TransactionItem> itemList){
        if(itemList == null){
            throw new IllegalArgumentException(
                    "Invalid Parameter. Transaction Items cannot be Null."
            );
        }
        for(TransactionItem item: itemList){
            if(item == null){
                throw new IllegalArgumentException(
                        "Transaction item cannot contain Null item."
                );
            }
        }
        if(itemList.isEmpty()){
            throw new IllegalArgumentException(
                    "Cannot record transactions without item details."
            );
        }
        return itemList;
    }

    public String getTransactionId(){
        return this.transactionId;
    }

    public Instant getTransactionDate(){
        return this.transactionDate;
    }

    public List<TransactionItem> getTransactionItems(){
        return this.transactionItems;
    }
}
