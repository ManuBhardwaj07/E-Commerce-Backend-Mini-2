package com.ecommerce.backend;

import com.ecommerce.backend.model.CartItem;
import com.ecommerce.backend.model.Order;
import com.ecommerce.backend.model.Product;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class Store {
    private final List<Product> products = new ArrayList<>();
    private final List<CartItem> cart = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private final AtomicInteger orderIdGenerator = new AtomicInteger(1);

    public Store() {
        products.add(new Product(1, "⚡ Gaming Mouse", "Lightning-fast RGB gaming mouse", 49.99, 100));
        products.add(new Product(2, "🎮 Mechanical Keyboard", "Cherry MX switches, RGB backlit", 129.99, 50));
        products.add(new Product(3, "🔋 SuperCharge USB-C", "100W ultra-fast charger", 39.95, 200));
        products.add(new Product(4, "🎧 Sonic Headphones", "Studio-quality ANC headphones", 199.99, 30));
        products.add(new Product(5, "💻 Wireless Trackpad", "Precision glass trackpad", 59.99, 80));
        products.add(new Product(6, "🖥️ 4K Webcam", "Crystal clear 4K streaming", 149.99, 25));
        products.add(new Product(7, "🎯 Gaming Mousepad", "Extended XXL RGB mousepad", 34.99, 120));
        products.add(new Product(8, "🌟 Phone Stand", "Premium aluminum phone stand", 24.99, 200));
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public List<CartItem> getCart() {
        return Collections.unmodifiableList(cart);
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public String addToCart(int productId, int quantity) {
        if (quantity < 1) {
            return "Quantity must be at least 1";
        }
        Optional<Product> productOpt = products.stream()
                .filter(product -> product.getId() == productId)
                .findFirst();
        if (productOpt.isEmpty()) {
            return "Product not found";
        }
        Product product = productOpt.get();
        if (product.getStock() < quantity) {
            return "Insufficient stock";
        }

        CartItem existing = cart.stream()
                .filter(item -> item.getProduct().getId() == productId)
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
        } else {
            cart.add(new CartItem(product, quantity));
        }
        product.setStock(product.getStock() - quantity);
        return null;
    }

    public Order checkout() {
        if (cart.isEmpty()) {
            return null;
        }
        int orderId = orderIdGenerator.getAndIncrement();
        double total = cart.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        Order order = new Order(orderId, new ArrayList<>(cart), total, Instant.now().toString());
        orders.add(order);
        cart.clear();
        return order;
    }
}
