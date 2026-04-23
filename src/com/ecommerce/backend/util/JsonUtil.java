package com.ecommerce.backend.util;

import com.ecommerce.backend.model.CartItem;
import com.ecommerce.backend.model.Order;
import com.ecommerce.backend.model.Product;
import java.util.List;
import java.util.StringJoiner;

public class JsonUtil {
    public static String toJson(List<?> items) {
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (Object item : items) {
            if (item instanceof Product) {
                joiner.add(toJson((Product) item));
            } else if (item instanceof CartItem) {
                joiner.add(toJson((CartItem) item));
            } else if (item instanceof Order) {
                joiner.add(toJson((Order) item));
            } else {
                joiner.add(escape(String.valueOf(item)));
            }
        }
        return joiner.toString();
    }

    public static String toJson(Product product) {
        return "{"
                + "\"id\":" + product.getId()
                + ",\"name\":\"" + escape(product.getName()) + "\""
                + ",\"description\":\"" + escape(product.getDescription()) + "\""
                + ",\"price\":" + product.getPrice()
                + ",\"stock\":" + product.getStock()
                + "}";
    }

    public static String toJson(CartItem item) {
        return "{"
                + "\"product\":" + toJson(item.getProduct())
                + ",\"quantity\":" + item.getQuantity()
                + "}";
    }

    public static String toJson(Order order) {
        return "{"
                + "\"id\":" + order.getId()
                + ",\"items\":" + toJson(order.getItems())
                + ",\"total\":" + order.getTotal()
                + ",\"orderedAt\":\"" + escape(order.getOrderedAt()) + "\""
                + "}";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
