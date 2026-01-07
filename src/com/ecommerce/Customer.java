package com.ecommerce;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private final int customerId;
    private String name;
    private final List<Product> shoppingCart;

    public Customer(int customerId, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        this.customerId = customerId;
        this.name = name;
        this.shoppingCart = new ArrayList<>();
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        this.name = name;
    }

    public List<Product> getShoppingCart() {
        // return unmodifiable view to preserve encapsulation
        return Collections.unmodifiableList(shoppingCart);
    }

    public void addToCart(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        shoppingCart.add(product);
        System.out.println("Added to cart: " + product.getName());
    }

    public void removeFromCart(Product product) {
        if (product == null) {
            return;
        }
        if (shoppingCart.remove(product)) {
            System.out.println("Removed from cart: " + product.getName());
        } else {
            System.out.println("Product not found in cart: " + product.getName());
        }
    }

    public double calculateCartTotal() {
        double total = 0.0;
        for (Product p : shoppingCart) {
            total += p.getPrice();
        }
        return total;
    }

    public void clearCart() {
        shoppingCart.clear();
    }

    @Override
    public String toString() {
        return "Customer{id=" + customerId +
                ", name='" + name + '\'' +
                ", cartSize=" + shoppingCart.size() +
                '}';
    }
}
