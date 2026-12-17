package com.abhi.inventory.model;

public class Product {
    private final String id;
    private ProductStatus status;
    private String name;
    private String desc;
    private String category;
    private double price;
    private int quantity;
    private int qtyThreshold;

    public Product(String id, String name, String desc, String category, double price, int quantity, int qtyThreshold){
        this.id = id;
        this.status = ProductStatus.ACTIVE;
        this.setName(name);
        this.desc = desc;
        this.category = category;
        this.setPrice(price);
        this.setQuantity(quantity);
        this.setQtyThreshold(qtyThreshold);
    }

    public Product(Product product){
        this.id = product.id;
        this.status = product.status;
        this.name = product.name;
        this.desc = product.desc;
        this.category = product.category;
        this.price = product.price;
        this.quantity = product.quantity;
        this.qtyThreshold = product.qtyThreshold;
    }

    public void toggleStatus(){
        if(this.status == ProductStatus.ACTIVE){
            this.status = ProductStatus.INACTIVE;
        }
        else this.status = ProductStatus.ACTIVE;
    }

    // === GETTERS ===
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getQtyThreshold() {
        return qtyThreshold;
    }


    // === SETTERS ===
    public void setName(String name) {
        if(name.isEmpty()){
            throw new IllegalArgumentException(
                    "Product name cannot be empty."
            );
        }
        this.name = name;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        if(price <= 0){
            throw new IllegalArgumentException(
              "Selling price must be greater than 0."
            );
        }

        this.price = price;
    }

    public void setQuantity(int quantity) {
        if(quantity < 0){
            throw new IllegalArgumentException(
                    "Quantity must be greater than 0."
            );
        }

        this.quantity = quantity;
    }

    public void checkProductAvailability(int quantity){
        if(quantity <= 0){
            throw new IllegalArgumentException(
                    "Invalid Quantity. Purchased quantity cannot be below 1."
            );
        }
        if(this.quantity < quantity){
            throw new IllegalArgumentException(
                    "Unable to proceed. Quantity over available stock."
            );
        }
    }

    public void updatePurchasedQuantity(int quantity){
        checkProductAvailability(quantity);
        setQuantity(getQuantity() - quantity);
    }

    public void setQtyThreshold(int qtyThreshold) {
        if(qtyThreshold <=0){
            throw new IllegalArgumentException(
                    "Quantity threshold must be greater than 0."
            );
        }

        this.qtyThreshold = qtyThreshold;
    }

}
