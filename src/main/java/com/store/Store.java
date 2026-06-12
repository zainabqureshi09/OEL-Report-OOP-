package com.store;

import java.util.ArrayList;
import java.util.List;

/**
 * DATA MANAGEMENT: Store class manages the product inventory.
 */
public class Store {
    private List<Product> inventory;

    public Store() {
        this.inventory = new ArrayList<>();
        // Pre-load some products
        inventory.add(new Electronics("E001", "Laptop", 1200.0, 10, "Dell"));
        inventory.add(new Electronics("E002", "Smartphone", 800.0, 15, "Samsung"));
        inventory.add(new Clothing("C001", "T-Shirt", 25.0, 50, "L"));
        inventory.add(new Clothing("C002", "Jeans", 45.0, 30, "M"));
    }

    public void addProduct(Product product) {
        inventory.add(product);
    }

    public List<Product> getInventory() {
        return inventory;
    }

    public void deleteProduct(Product product) {
        inventory.remove(product);
    }
    
    public void updateProduct(int index, Product updatedProduct) {
        if (index >= 0 && index < inventory.size()) {
            inventory.set(index, updatedProduct);
        }
    }
}
