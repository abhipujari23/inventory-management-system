package com.abhi.inventory.service;

import com.abhi.inventory.model.Cart;
import com.abhi.inventory.model.Product;
import com.abhi.inventory.model.ProductStatus;
import persistence.ProductRepository;

import java.io.IOException;
import java.util.*;

public class ProductService {
    private final ProductRepository productRepository;
    private final Map<String, Product> products;

    public ProductService(ProductRepository productRepository) throws IOException {
        this.products = productRepository.loadProducts();
        this.productRepository = productRepository;
    }



    public void insertProduct(String id, String name, String desc, String category, double price, int quantity, int qtyThreshold){
        if(products.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Product already exists."
            );
        }
        products.put(id, new Product(id, name, desc, category, price, quantity, qtyThreshold));
    }

    public void updateStock(String id, int quantity){
        if(!products.containsKey(id)) {
            throw new IllegalArgumentException(
                    "ID Invalid."
            );
        }
        Product product = products.get(id);
        product.setQuantity(quantity);
    }

    public Map<String, Product> filterProducts(ProductStatus status) {
        Map<String, Product> filteredProducts = new HashMap<>();

        for(Product product: products.values()){
            if(product.getStatus() == status){
                filteredProducts.put(product.getId(), new Product(product));
            }
        }
        return filteredProducts;
    }

    public Map<String, Product> viewAllProducts() {
        Map<String, Product> filteredProducts = new HashMap<>();

        for(Product product: products.values()){
            filteredProducts.put(product.getId(), new Product(product));
        }
        return filteredProducts;
    }

    private Product productFetch(String productId){
        if(!products.containsKey(productId)){
            throw new IllegalArgumentException(
                    "Invalid ID"
            );
        }
        return products.get(productId);
    }

    public void toggleProductStatus(String productId){
        productFetch(productId).toggleStatus();
    }

    public Product searchProductById(String id){
        return new Product(productFetch(id));
    }

    public ArrayList<Product> searchProductByName(String name){
        ArrayList<Product> productList = new ArrayList<>();
        if(name == null){
            throw new IllegalArgumentException(
                    "Invalid Input."
            );
        }
        String normalizedName = name.toLowerCase(Locale.ROOT);

        for(Product product: products.values()){
            String item = product.getName().toLowerCase(Locale.ROOT);
            if(item.contains(normalizedName)){
                productList.add(new Product(product));
            }
        }
        return productList;
    }

    public Map<String, Double> checkoutProducts(Cart cart){
        Map<String, Double> checkoutResult = new HashMap<>();
        Set<String> cartItems = cart.viewItems().keySet();

        for (String item: cartItems){
            if(!products.containsKey(item)){
                throw new IllegalArgumentException(
                        "Product " + item + " not found"
                );
            }
            productFetch(item).checkProductAvailability(cart.viewItems().get(item));
        }
        for(String item: cartItems){
            Product product = productFetch(item);
            int totalQuantity = cart.viewItems().get(item);
            double subTotal = totalQuantity * product.getPrice();
            product.updatePurchasedQuantity(totalQuantity);
            checkoutResult.put(product.getId(), subTotal);
        }
        return checkoutResult;
    }

    public Map<String, Product> viewLowStockItems(){
        Map<String, Product> lowStockItems = new HashMap<>();

        for(Product item : products.values()){
            if(item.getQuantity() <= item.getQtyThreshold() && item.getQuantity() != 0){
                lowStockItems.put(item.getId(), new Product(item));
            }
        }

        return lowStockItems;
    }

    public Map<String, Product> viewOutOfStockItems(){
        Map<String, Product> outOfStockItems = new HashMap<>();

        for(Product item : products.values()){
            if(item.getQuantity() == 0){
                outOfStockItems.put(item.getId(), new Product(item));
            }
        }
        return outOfStockItems;
    }

    public void addItemsToCart(Cart cart, String productId, int quantity){
        if(searchProductById(productId) == null){
            throw new IllegalArgumentException(
                    "Invalid Product Id."
            );
        }
        Product result = searchProductById(productId);
        if(result.getStatus().equals(ProductStatus.INACTIVE)){
            throw new IllegalArgumentException(
                    "Product Inactive. Unable to add to cart."
            );
        }
        if(quantity > result.getQuantity()){
            throw new IllegalArgumentException(
                    "Purchase quantity exceeds available stock."
            );
        }
        cart.addItem(productId, quantity);
    }
}
