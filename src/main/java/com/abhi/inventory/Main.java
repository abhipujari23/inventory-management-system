package com.abhi.inventory;

import com.abhi.inventory.model.Cart;
import com.abhi.inventory.model.Product;
import com.abhi.inventory.model.ProductStatus;
import com.abhi.inventory.service.ProductService;

import java.time.Instant;
import java.util.*;

import static java.lang.System.exit;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int mainMenuChoice;
        int subMenuChoice;
        ProductService productService = new ProductService();
        Cart cart = new Cart();

        System.out.println("Starting Inventory Management System");

        while (true){
            viewMenu();
            mainMenuChoice = acceptIntInput(scanner, Set.of(1, 2, 3, 4, 5, 6, 0));

            switch (mainMenuChoice){
                case 1:
                    while (true){
                        System.out.println("Enter Product ID: ");
                        String id = scanner.nextLine();
                        System.out.println("Enter Product Name: ");
                        String name = scanner.nextLine();
                        System.out.println("Enter Product Description: ");
                        String desc = scanner.nextLine();
                        System.out.println("Enter Product Category: ");
                        String category = scanner.nextLine();
                        System.out.println("Enter Product Price: ");
                        String price = scanner.nextLine();
                        System.out.println("Enter Product Quantity: ");
                        String quantity = scanner.nextLine();
                        System.out.println("Enter minimum product availability: ");
                        String qtyThreshold = scanner.nextLine();

                        try {
                            productService.insertProduct(id, name, desc, category, Double.parseDouble(price), Integer.parseInt(quantity), Integer.parseInt(qtyThreshold));
                            System.out.println("Product added successfully.");
                        } catch (IllegalArgumentException e){
                            System.out.println(e.getMessage());
                        }

                        System.out.println("Add another product? (Y/n): ");
                        String next = scanner.nextLine();
                        if (!next.equalsIgnoreCase("Y")) {
                            break;
                        }
                    }
                    break;

                case 2:
                    viewStockMenu();
                    subMenuChoice = acceptIntInput(scanner, Set.of(1, 2, 3, 4, 0));
                    if(subMenuChoice == 1){
                        productService.viewAllProducts();
                    }

                    if(subMenuChoice == 2) {
                        System.out.println("Enter Product Id: ");
                        String id = scanner.nextLine();
                        System.out.println("Enter updated Quantity: ");
                        String quantity = scanner.nextLine();

                        try {
                            productService.updateStock(id, Integer.parseInt(quantity));
                            System.out.println("Product stock updated successfully.");
                        } catch (IllegalArgumentException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    }

                    if(subMenuChoice == 3){
                        Map<String, Product> lowStockResult = productService.viewLowStockItems();

                        if(lowStockResult.isEmpty()){
                            System.out.println("No products match the search criteria: Low Stock");
                            break;
                        }
                        for( Product item : lowStockResult.values() ){
                            viewProductInfo(item);
                        }
                    }
                    if(subMenuChoice == 4){
                        Map<String, Product> outOfStockResult = productService.viewOutOfStockItems();

                        if(outOfStockResult.isEmpty()){
                            System.out.println("No products match the search criteria: Out of Stock.");
                            break;
                        }
                        for( Product item : outOfStockResult.values() ){
                            viewProductInfo(item);
                        }
                    }
                    break;

                case 3:
                    while(true) {
                        viewProductsMenu();
                        subMenuChoice = acceptIntInput(scanner, Set.of(1, 2, 3, 0));
                        if (subMenuChoice == 0) {
                            break;
                        }
                        if(subMenuChoice == 1){
                            try {
                                Map<String, Product> result = productService.viewAllProducts();
                                displayResult(result);
                            } catch (IllegalArgumentException e){
                                System.out.println("Error: " + e.getMessage());
                            }
                        }
                        if(subMenuChoice == 2){
                            Map<String, Product> result = productService.filterProducts(ProductStatus.ACTIVE);
                            displayResult(result);
                        }
                        if(subMenuChoice == 3){
                            Map<String, Product> result = productService.filterProducts(ProductStatus.INACTIVE);
                            displayResult(result);
                        }
                    }
                    break;

                case 4:
                    searchProductMenu();
                    subMenuChoice = acceptIntInput(scanner, Set.of(1, 2, 0));
                    if(subMenuChoice == 1){
                        System.out.println("Enter Product Id: ");
                        String id = scanner.nextLine();
                        try {
                            viewProductInfo(productService.searchProductById(id));
                        } catch (IllegalArgumentException e){
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    if(subMenuChoice == 2){
                        String productName = scanner.nextLine();
                        try {
                            ArrayList<Product> result = productService.searchProductByName(productName);
                            if (!result.isEmpty()) {
                                for (Product item : result) {
                                    viewProductInfo(item);
                                }
                            }
                            else { System.out.println("No Product Found"); }
                        } catch (IllegalArgumentException e){
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    break;

                case 5:
                    while (true){
                        System.out.println("""
                            === Register Menu ===
                            1. View Product List
                            2. Add to cart
                            0. Exit
                            
                            Select the preferred option: 
                        """);
                        subMenuChoice = acceptIntInput(scanner, Set.of(1, 2, 0));
                        if(subMenuChoice == 1){
                            displayResult(productService.filterProducts(ProductStatus.ACTIVE));
                        }
                        if(subMenuChoice == 2){
                            System.out.println("Enter Product Id: ");
                            String id = scanner.nextLine();
                            System.out.println("Enter quantity to purchase: ");
                            String quantity = scanner.nextLine();
                            try {
                                productService.addItemsToCart(cart, id, Integer.parseInt(quantity));
                                System.out.println("Product successfully added to cart.");
                            } catch (IllegalArgumentException e){
                                System.out.println("Error: " + e.getMessage());
                            }
                        }
                        if(subMenuChoice == 0){
                            break;
                        }
                    }
                    break;

                case 6:
                    if(false){
                        try{
                            Map<String, Double> checkoutResult = productService.checkoutProducts(cart);
                            displayCheckoutResult(checkoutResult, productService);
                        } catch (IllegalArgumentException e){
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                    else {
                        System.out.println("Cart empty! Add items to proceed.");
                    }
                    break;

                case 0:
                    exit(0);

                default:
                    System.out.println("Invalid Choice! Please try again.");
                    break;
            }
        }

    }

    public static int acceptIntInput(Scanner scanner, Set<Integer> validInputs){

        String choice;
        int _choice;
        while(true){
            try{System.out.println("Enter preferred option: ");
                choice = scanner.nextLine();
                if(!choice.matches("[0-9]+")) {
                    throw new IllegalArgumentException(
                            "Only integers 0-9 allowed."
                    );
                }
                _choice = Integer.parseInt(choice);
                if(!validInputs.contains(_choice)){
                    throw new IllegalArgumentException(
                            "Invalid option selected. Please select a valid option!"
                    );
                }
                break;
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
        return _choice;
    }

    public static void viewMenu(){
        System.out.println("""
                === Register Menu ===
                1. Add Product
                2. View Current Stock
                3. View Products
                4. Search Product
                5. Add Items to cart
                6. Checkout
                0. Exit
                """);
    }

    public static void viewProductsMenu(){
        System.out.println("""
                === Register Menu ===
                1. View All Products
                2. View Active Products
                3. View Inactive Products
                0. Main Menu
                """);
    }

    public static void viewStockMenu(){
        System.out.println("""
                === Register Menu ===
                1. View All Stock
                2. Update Product Stock
                3. View Low Stock Items
                4. View Out of Stock Items
                0. Main Menu
                """);
    }

    public static void searchProductMenu(){
        System.out.println("""
                === Register Menu ===
                1. Search Product by ID
                2. Search Product by Name
                """);
    }

    public static void displayResult(Map<String, Product> result) {
        if (!result.isEmpty()) {
            for (Product item : result.values()) {
                viewProductInfo(item);
            }
            System.out.println("Products found: " + result.size());
        }
    }

    public static void displayCheckoutResult(Map<String, Double> result, ProductService productService){
        System.out.println("""
                Checkout Successful!
                
                Product Details:
                ===============================================
                """);

        for (String item : result.keySet()){
            System.out.printf("""
                    %s   -   %2f
                    %n""", productService.searchProductById(item).getName(), result.get(item));
        }
    }

    public static void viewProductInfo(Product product){
        System.out.printf("""
                === Product Information ===
                Product ID: %s
                Product Status: %s
                Product Name: %s
                Product Description: %s
                Product Category: %s
                Product Price: %.2f
                Product Quantity: %d
                Product Quantity Threshold: %d
                """, product.getId(), product.getStatus(), product.getName(), product.getDesc(), product.getCategory(), product.getPrice(), product.getQuantity(), product.getQtyThreshold());

    }

}