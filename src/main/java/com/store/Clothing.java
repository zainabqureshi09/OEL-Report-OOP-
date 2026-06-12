package com.store;

/**
 * INHERITANCE: Clothing extends Product
 */
public class Clothing extends Product {
    private String size;

    public Clothing(String id, String name, double price, int stock, String size) {
        super(id, name, price, stock);
        this.size = size;
    }

    @Override
    public String getCategory() {
        return "Clothing (Size: " + size + ")";
    }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
}
