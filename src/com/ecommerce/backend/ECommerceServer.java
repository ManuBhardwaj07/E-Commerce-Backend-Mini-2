package com.ecommerce.backend;

import com.ecommerce.backend.model.CartItem;
import com.ecommerce.backend.model.Order;
import com.ecommerce.backend.model.Product;
import com.ecommerce.backend.util.JsonUtil;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ECommerceServer {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        Store store = new Store();
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new RootHandler());
        server.createContext("/products", new ProductsHandler(store));
        server.createContext("/cart", new CartHandler(store));
        server.createContext("/cart/add", new AddToCartHandler(store));
        server.createContext("/order", new OrderHandler(store));
        server.createContext("/orders", new OrdersHandler(store));

        server.setExecutor(null);
        server.start();

        System.out.println("E-Commerce backend started at http://localhost:" + PORT);
    }

            private static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed", "text/plain; charset=UTF-8");
                return;
            }

            String html = Files.readString(Path.of("src/com/ecommerce/backend/ui.html"), StandardCharsets.UTF_8);
            sendResponse(exchange, 200, html, "text/html; charset=UTF-8");
        }
    }

    private static class ProductsHandler implements HttpHandler {
        private final Store store;

        ProductsHandler(Store store) {
            this.store = store;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}", "application/json; charset=UTF-8");
                return;
            }
            List<Product> products = store.getProducts();
            sendResponse(exchange, 200, JsonUtil.toJson(products), "application/json; charset=UTF-8");
        }
    }

    private static class CartHandler implements HttpHandler {
        private final Store store;

        CartHandler(Store store) {
            this.store = store;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}", "application/json; charset=UTF-8");
                return;
            }
            sendResponse(exchange, 200, JsonUtil.toJson(store.getCart()), "application/json; charset=UTF-8");
        }
    }

    private static class AddToCartHandler implements HttpHandler {
        private final Store store;

        AddToCartHandler(Store store) {
            this.store = store;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}", "application/json; charset=UTF-8");
                return;
            }
            String body = readRequestBody(exchange);
            Map<String, String> query = parseQuery(body);
            if (query.isEmpty()) {
                query = parseQuery(exchange.getRequestURI().getRawQuery());
            }
            int productId = Integer.parseInt(query.getOrDefault("productId", "0"));
            int quantity = Integer.parseInt(query.getOrDefault("quantity", "1"));

            String result = store.addToCart(productId, quantity);
            if (result != null) {
                sendResponse(exchange, 400, "{\"error\":\"" + result + "\"}", "application/json; charset=UTF-8");
            } else {
                sendResponse(exchange, 200, "{\"message\":\"Product added to cart\"}", "application/json; charset=UTF-8");
            }
        }
    }

    private static class OrderHandler implements HttpHandler {
        private final Store store;

        OrderHandler(Store store) {
            this.store = store;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}", "application/json; charset=UTF-8");
                return;
            }
            Order order = store.checkout();
            if (order == null) {
                sendResponse(exchange, 400, "{\"error\":\"Cart is empty\"}", "application/json; charset=UTF-8");
                return;
            }
            sendResponse(exchange, 200, JsonUtil.toJson(order), "application/json; charset=UTF-8");
        }
    }

    private static class OrdersHandler implements HttpHandler {
        private final Store store;

        OrdersHandler(Store store) {
            this.store = store;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}", "application/json; charset=UTF-8");
                return;
            }
            sendResponse(exchange, 200, JsonUtil.toJson(store.getOrders()), "application/json; charset=UTF-8");
        }
    }

    private static String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream input = exchange.getRequestBody();
        byte[] bytes = input.readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8).trim();
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> result = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return result;
        }
        String[] pairs = rawQuery.split("[&\\n]");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                result.put(parts[0], parts[1]);
            }
        }
        return result;
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
        sendResponse(exchange, statusCode, body, "application/json; charset=UTF-8");
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String body, String contentType) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(statusCode, response.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}


