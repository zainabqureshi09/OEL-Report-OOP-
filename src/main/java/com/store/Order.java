package com.store;

import java.util.ArrayList;
import java.util.List;

/**
 * COMPOSITION: Order contains a list of Products and a Customer.
 */
public class Order {
    private Customer customer;
    private List<Product> cartItems;
    private double totalAmount;

    public Order(Customer customer) {
        this.customer = customer;
        this.cartItems = new ArrayList<>();
        this.totalAmount = 0;
    }

    public void addProduct(Product product) {
        if (product.getStock() > 0) {
            cartItems.add(product);
            product.setStock(product.getStock() - 1);
            totalAmount += product.getPrice();
        }
    }

    public List<Product> getCartItems() {
        return cartItems;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void clear() {
        cartItems.clear();
        totalAmount = 0;
    }
}
