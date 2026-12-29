package com.cnole.copilot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages a collection of products using their unique ID as the key.
 * This class supports adding, removing, retrieving, listing, and updating products.
 */
public class InventoryManager {

    private final Map<String, Product> inventory = new LinkedHashMap<>();

    /**
     * Adds a product to the inventory.
     *
     * @param product the product to add; must not be null and must have a non-blank ID
     * @throws IllegalArgumentException if the product is null or has an invalid ID
     */
    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }

        String id = product.getId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product ID must not be null or blank");
        }

        inventory.put(id, product);
    }

    /**
     * Removes a product from the inventory by its ID.
     *
     * @param id the product ID to remove
     * @throws IllegalArgumentException if the ID is null or blank
     */
    public void removeProduct(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be null or blank");
        }

        inventory.remove(id);
    }

    /**
     * Retrieves a product by its ID.
     *
     * @param id the product ID
     * @return the matching product
     * @throws IllegalArgumentException if the ID is invalid or the product does not exist
     */
    public Product getProduct(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be null or blank");
        }

        Product product = inventory.get(id);
        if (product == null) {
            throw new IllegalArgumentException("Product with ID " + id + " does not exist");
        }

        return product;
    }

    /**
     * Returns a list of all products currently in inventory.
     *
     * @return a new list containing all inventory products
     */
    public List<Product> listProducts() {
        return new ArrayList<>(inventory.values());
    }

    /**
     * Replaces an existing product in the inventory.
     *
     * @param id the ID of the product to update
     * @param updatedProduct the new product data
     * @throws IllegalArgumentException if the ID is invalid, the product is null,
     *                                  or the updated product ID does not match the provided ID
     */
    public void updateProduct(String id, Product updatedProduct) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be null or blank");
        }
        if (updatedProduct == null) {
            throw new IllegalArgumentException("Updated product must not be null");
        }

        String updatedId = updatedProduct.getId();
        if (updatedId == null || updatedId.isBlank()) {
            throw new IllegalArgumentException("Updated product ID must not be null or blank");
        }

        if (!id.equals(updatedId)) {
            throw new IllegalArgumentException("Updated product ID must match the provided ID");
        }

        inventory.put(id, updatedProduct);
    }

    /**
     * Updates the quantity of an existing product.
     *
     * @param id the product ID
     * @param quantity the new quantity; must be zero or greater
     * @throws IllegalArgumentException if the ID is invalid, the quantity is negative,
     *                                  or the product does not exist
     */
    public void updateProductQuantity(String id, int quantity) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be null or blank");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        Product product = inventory.get(id);
        if (product == null) {
            throw new IllegalArgumentException("Product with ID " + id + " does not exist");
        }

        product.setQuantity(quantity);
    }

    //method main
    public static void main(String[] args) {
        InventoryManager manager = new InventoryManager();

        // Create some products
        Product product1 = new Product("1", "Laptop", 10);
        Product product2 = new Product("2", "Smartphone", 20);

        // Add products to inventory
        manager.addProduct(product1);
        manager.addProduct(product2);

        // List all products
        System.out.println("All Products:");
        for (Product product : manager.listProducts()) {
            System.out.println(product);
        }

        // Update product quantity
        manager.updateProductQuantity("1", 15);
        System.out.println("\nUpdated Product 1 Quantity:");
        System.out.println(manager.getProduct("1"));

        // Remove a product
        manager.removeProduct("2");
        System.out.println("\nAll Products after removing Product 2:");
        for (Product product : manager.listProducts()) {
            System.out.println(product);
        }
    }
}