package com.cnole.copilot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class InventoryManagerTest {

    @Test
    void listProductsShouldReturnEmptyListInitially() {
        InventoryManager manager = new InventoryManager();

        assertTrue(manager.listProducts().isEmpty());
    }

    @Test
    void addProductShouldStoreProductInInventory() {
        InventoryManager manager = new InventoryManager();
        Product product = new Product("1", "Laptop", 10);

        manager.addProduct(product);

        assertEquals(1, manager.listProducts().size());
        assertEquals("1", manager.getProduct("1").getId());
        assertEquals("Laptop", manager.getProduct("1").getName());
        assertEquals(10, manager.getProduct("1").getQuantity());
    }

    @Test
    void getProductShouldReturnExistingProduct() {
        InventoryManager manager = new InventoryManager();
        Product product = new Product("2", "Smartphone", 20);

        manager.addProduct(product);

        Product found = manager.getProduct("2");

        assertEquals(product, found);
    }

    @Test
    void removeProductShouldDeleteProductFromInventory() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));
        manager.addProduct(new Product("2", "Smartphone", 20));

        manager.removeProduct("1");

        assertEquals(1, manager.listProducts().size());
        assertThrows(IllegalArgumentException.class, () -> manager.getProduct("1"));
    }

    @Test
    void listProductsShouldReturnDefensiveCopy() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));

        List<Product> products = manager.listProducts();
        products.clear();

        assertEquals(1, manager.listProducts().size());
    }

    @Test
    void updateProductShouldReplaceExistingProductWhenIdsMatch() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));

        manager.updateProduct("1", new Product("1", "Gaming Laptop", 5));

        Product updated = manager.getProduct("1");
        assertEquals("1", updated.getId());
        assertEquals("Gaming Laptop", updated.getName());
        assertEquals(5, updated.getQuantity());
    }

    @Test
    void updateProductShouldThrowWhenUpdatedIdDoesNotMatchProvidedId() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.updateProduct("1", new Product("2", "Smartphone", 20)));
    }

    @Test
    void updateProductQuantityShouldUpdateExistingQuantity() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));

        manager.updateProductQuantity("1", 15);

        Product product = manager.getProduct("1");
        assertEquals(15, product.getQuantity());
    }

    @Test
    void updateProductQuantityShouldAllowZero() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));

        manager.updateProductQuantity("1", 0);

        assertEquals(0, manager.getProduct("1").getQuantity());
    }

    @Test
    void addProductShouldRejectNullProduct() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.addProduct(null));
    }

    @Test
    void addProductShouldRejectNullOrBlankId() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.addProduct(new Product(null, "Laptop", 10)));
        assertThrows(IllegalArgumentException.class, () -> manager.addProduct(new Product("   ", "Laptop", 10)));
    }

    @Test
    void getProductShouldRejectNullOrBlankId() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.getProduct(null));
        assertThrows(IllegalArgumentException.class, () -> manager.getProduct("   "));
    }

    @Test
    void getProductShouldThrowWhenProductDoesNotExist() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.getProduct("missing"));
    }

    @Test
    void removeProductShouldRejectNullOrBlankId() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.removeProduct(null));
        assertThrows(IllegalArgumentException.class, () -> manager.removeProduct("   "));
    }

    @Test
    void updateProductShouldRejectNullProduct() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.updateProduct("1", null));
    }

    @Test
    void updateProductShouldRejectNullOrBlankUpdatedId() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class,
                () -> manager.updateProduct("1", new Product(null, "Laptop", 10)));
        assertThrows(IllegalArgumentException.class,
                () -> manager.updateProduct("1", new Product("   ", "Laptop", 10)));
    }

    @Test
    void updateProductQuantityShouldRejectNegativeQuantity() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));

        assertThrows(IllegalArgumentException.class, () -> manager.updateProductQuantity("1", -1));
    }

    @Test
    void updateProductQuantityShouldRejectNullOrBlankId() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.updateProductQuantity(null, 10));
        assertThrows(IllegalArgumentException.class, () -> manager.updateProductQuantity("   ", 10));
    }

    @Test
    void updateProductQuantityShouldThrowWhenProductDoesNotExist() {
        InventoryManager manager = new InventoryManager();

        assertThrows(IllegalArgumentException.class, () -> manager.updateProductQuantity("missing", 5));
    }

    @Test
    void updateProductShouldRejectBlankProvidedId() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));

        assertThrows(IllegalArgumentException.class, () -> manager.updateProduct("   ", new Product("1", "Laptop", 10)));
    }

    @Test
    void inventoryShouldKeepInsertionOrder() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(new Product("1", "Laptop", 10));
        manager.addProduct(new Product("2", "Smartphone", 20));

        List<Product> products = manager.listProducts();

        assertEquals("Laptop", products.get(0).getName());
        assertEquals("Smartphone", products.get(1).getName());
    }
}