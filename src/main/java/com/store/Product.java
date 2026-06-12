package com.store;

import javafx.beans.property.*;

/**
 * ABSTRACTION: This is an abstract class representing a generic product.
 * It cannot be instantiated directly.
 */
public abstract class Product {
    private StringProperty id;
    private StringProperty name;
    private DoubleProperty price;
    private IntegerProperty stock;

    public Product(String id, String name, double price, int stock) {
        // ENCAPSULATION: Using properties for JavaFX TableView binding and private fields
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
        this.price = new SimpleDoubleProperty(price);
        this.stock = new SimpleIntegerProperty(stock);
    }

    // POLYMORPHISM: Abstract method to be implemented by subclasses
    public abstract String getCategory();

    // Getters and Setters with Encapsulation
    public String getId() { return id.get(); }
    public void setId(String id) { this.id.set(id); }
    public StringProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public StringProperty nameProperty() { return name; }

    public double getPrice() { return price.get(); }
    public void setPrice(double price) { 
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.price.set(price); 
    }
    public DoubleProperty priceProperty() { return price; }

    public int getStock() { return stock.get(); }
    public void setStock(int stock) { 
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative");
        this.stock.set(stock); 
    }
    public IntegerProperty stockProperty() { return stock; }
}
