import java.util.ArrayList;
import java.util.List;

import com.ecommerce.Product;
import com.ecommerce.Customer;
import com.ecommerce.orders.Order;
import com.ecommerce.orders.Order.Status;


public class Main {

    public static void main(String[] args) {

        // 1. Create some products (browse catalog)
        Product laptop = new Product(1, "Laptop", 850.00);
        Product phone = new Product(2, "Smartphone", 450.00);
        Product headphones = new Product(3, "Headphones", 60.00);

        System.out.println("=== Available Products ===");
        System.out.println(laptop);
        System.out.println(phone);
        System.out.println(headphones);
        System.out.println();

        // 2. Create a customer
        Customer customer = new Customer(1001, "Deji");
        System.out.println("Created customer: " + customer);
        System.out.println();

        // 3. Customer adds products to the shopping cart
        try {
            customer.addToCart(laptop);
            customer.addToCart(phone);
            customer.addToCart(headphones);
        } catch (IllegalArgumentException e) {
            System.out.println("Error while adding to cart: " + e.getMessage());
        }

        System.out.println();
        System.out.println("Cart contents for " + customer.getName() + ":");
        for (Product p : customer.getShoppingCart()) {
            System.out.println("  " + p);
        }

        double cartTotal = customer.calculateCartTotal();
        System.out.println("Cart total: " + String.format("%.2f", cartTotal));
        System.out.println();

        // 4. Place an order from the cart
        if (customer.getShoppingCart().isEmpty()) {
            System.out.println("Cannot place order. Cart is empty.");
            return;
        }

        try {
            List<Product> orderProducts = new ArrayList<>(customer.getShoppingCart());
            Order order = new Order(5001, customer, orderProducts);

            // Update order status to simulate processing
            order.setStatus(Status.PROCESSING);

            System.out.println("=== Order Summary ===");
            System.out.println(order.getOrderSummary());

            // Simulate completion
            order.setStatus(Status.COMPLETED);
            System.out.println("Order status updated to: " + order.getStatus());

            // Clear the cart after successful order
            customer.clearCart();
            System.out.println("Shopping cart cleared after order.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not place order: " + e.getMessage());
        }

        System.out.println();
        System.out.println("Final customer info: " + customer);
    }
}
