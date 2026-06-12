package com.store;

/**
 * INHERITANCE: Electronics extends Product
 */
public class Electronics extends Product {
    private String brand;

    public Electronics(String id, String name, double price, int stock, String brand) {
        super(id, name, price, stock);
        this.brand = brand;
    }

    @Override
    public String getCategory() {
        return "Electronics (" + brand + ")";
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
}
