package services;

import dtos.Cart;
import dtos.Product;
import java.util.HashMap;
import java.util.Map;

public class CartService {
    private Map<String, Cart> carts = new HashMap<>();

    public Cart getCart(String userId) {
        return carts.computeIfAbsent(userId, Cart::new);
    }

    public void addToCart(String userId, Product product, int quantity) {
        getCart(userId).addItem(product, quantity);
    }

    public void removeFromCart(String userId, String productId) {
        getCart(userId).removeItem(productId);
    }

    public void updateQuantity(String userId, String productId, int quantity) {
        getCart(userId).updateQuantity(productId, quantity);
    }
}