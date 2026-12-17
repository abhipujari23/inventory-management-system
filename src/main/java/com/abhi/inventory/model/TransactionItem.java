package com.abhi.inventory.model;

import java.lang.management.BufferPoolMXBean;
import java.math.BigDecimal;

public class TransactionItem {
    private final String id;
    private final String name;
    private final double price;
    private final int quantity;
    private final BigDecimal subTotal;

    public TransactionItem(String id, String name, int quantity, double price, double subTotal){
        this.id = validateProductId(id);
        this.name = validateProductName(name);
        this.price = validatePrice(price);
        this.quantity = validateQuantity(quantity);
        this.subTotal = validateSubTotal(subTotal);
    }

    private String validateProductId(String transactionId){
        if(transactionId == null || transactionId.isBlank()){
            throw new IllegalArgumentException(
                    "Invalid ID."
            );
        }
        return transactionId;
    }

    private String validateProductName(String productName){
        if(productName == null || productName.isBlank()){
            throw new IllegalArgumentException(
                    "Invalid product name."
            );
        }
        return productName;
    }

    private double validatePrice(double price){
        if(price <= 0){
            throw new IllegalArgumentException(
                    "Invalid Price. Selling price must be greater than zero."
            );
        }
        return price;
    }

    private int validateQuantity(int quantity){
        if(quantity <= 0){
            throw new IllegalArgumentException(
                    "Invalid Quantity. Quantity must be greater than zero."
            );
        }
        return quantity;
    }

    private BigDecimal validateSubTotal(double subTotal){

        if(Double.isNaN(subTotal)){
            throw new IllegalArgumentException(
                    "Invalid Input. NaN!"
            );
        }
        if(Double.isInfinite(subTotal)){
            throw new IllegalArgumentException(
                    "Invalid Input. Infinity is not a valid input."
            );
        }
        BigDecimal _subTotal = BigDecimal.valueOf(subTotal);
        BigDecimal _quantity = BigDecimal.valueOf(quantity);
        BigDecimal _price = BigDecimal.valueOf(price);
        if(subTotal <= 0){
            throw new IllegalArgumentException(
                    "Subtotal cannot be zero or below."
            );
        }
        int subTotalComparison = _subTotal.compareTo(_quantity.multiply(_price));
        if(subTotalComparison == -1){
            throw new IllegalArgumentException(
                    "Subtotal Incorrect. Subtotal below the price and total purchased quantity."
            );
        }
        if(subTotalComparison == 1){
            throw new IllegalArgumentException(
                    "Subtotal Incorrect. Subtotal above the price and total purchased quantity."
            );
        }
        return BigDecimal.valueOf(subTotal);
    }

    public String getId(){
        return this.id;
    }

    public String getName(){
        return this.name;
    }

    public double getPrice(){
        return this.price;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public BigDecimal getSubTotal(){

        return this.subTotal;
    }
}
