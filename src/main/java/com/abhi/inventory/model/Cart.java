package com.abhi.inventory.model;

import com.abhi.inventory.service.ProductService;

import java.util.HashMap;
import java.util.Map;

public class Cart {
    private final Map<String, Integer> cart = new HashMap<>();

    public void addItem(String productId, int quantity){
        if(productId == null){
            throw new IllegalArgumentException(
                    "Product ID cannot be null."
            );
        }
        if(productId.isBlank()) {
            throw new IllegalArgumentException(
                    "Product ID required."
            );
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Purchase quantity must be above zero."
            );
        }
        cart.put(productId, quantity);
    }

    public Map<String, Integer> viewItems(){
        return new HashMap<>(cart);
    }

    public boolean removeItem(String productId){
        return cart.remove(productId) != null;
    }

    public boolean isEmpty(){
        return cart.isEmpty();
    }

    public void clear(){
        cart.clear();
    }
}
