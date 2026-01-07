package com.ecommerce.orders;

import com.ecommerce.Customer;
import com.ecommerce.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {

    public enum Status {
        NEW,
        PROCESSING,
        COMPLETED,
        CANCELLED
    }

    private final int orderId;
    private final Customer customer;
    private final List<Product> products;
    private double orderTotal;
    private Status status;

    public Order(int orderId, Customer customer, List<Product> products) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product");
        }
        this.orderId = orderId;
        this.customer = customer;
        this.products = new ArrayList<>(products);
        this.orderTotal = calculateTotal();
        this.status = Status.NEW;
    }

    private double calculateTotal() {
        double total = 0.0;
        for (Product p : products) {
            total += p.getPrice();
        }
        return total;
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public double getOrderTotal() {
        return orderTotal;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = newStatus;
    }

    public String getOrderSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(orderId).append("\n");
        sb.append("Customer: ").append(customer.getName()).append(" (ID ").append(customer.getCustomerId()).append(")\n");
        sb.append("Status: ").append(status).append("\n");
        sb.append("Products:\n");
        for (Product p : products) {
            sb.append("  - ").append(p.getName())
              .append(" @ ").append(String.format("%.2f", p.getPrice()))
              .append("\n");
        }
        sb.append("Total: ").append(String.format("%.2f", orderTotal)).append("\n");
        return sb.toString();
    }
}
