package com.example.it211_session11_bai3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class It211Session11Bai3Application {
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    public It211Session11Bai3Application(ProductRepository productRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }
    public void addProductToCart(String userId, String productId, int quantity) {
        if (quantity <= 0) {throw new IllegalArgumentException("Quantity must be greater than 0");}
        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (product.getStock() < quantity) {throw new IllegalArgumentException("Insufficient stock");}
        ShoppingCart cart = cartRepository.findByUserId(userId).orElse(new ShoppingCart(userId));
        CartItem existingItem = cart.findItem(productId);
        if (existingItem != null) {
            int newQuantity = existingItem.getQuantity() + quantity;
            if (newQuantity > product.getStock()) {
                throw new IllegalArgumentException("Insufficient stock");
            }
            existingItem.setQuantity(newQuantity);
            existingItem.setPrice(product.getPrice());
        } else {
            cart.getItems().add(new CartItem(productId, quantity, product.getPrice()));
        }
        cartRepository.save(cart);
    }

    public void updateProductQuantity(String userId, String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        ShoppingCart cart = cartRepository.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("Cart not found"));
        CartItem item = cart.findItem(productId);
        if (item == null) {
            throw new IllegalArgumentException("Item not found in cart");
        }
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());
        cartRepository.save(cart);
    }
    public void removeProductFromCart(String userId, String productId) {
        ShoppingCart cart = cartRepository.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("Cart not found"));
        cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        cartRepository.save(cart);
    }


    public static class Product {
        private String id;
        private int stock;
        private double price;
        public Product(String id, int stock, double price) {
            this.id = id;
            this.stock = stock;
            this.price = price;
        }
        public String getId() {
            return id;
        }
        public int getStock() {
            return stock;
        }
        public double getPrice() {
            return price;
        }
    }

    public static class CartItem {
        private String productId;
        private int quantity;
        private double price;
        public CartItem(String productId, int quantity, double price) {
            this.productId = productId;
            this.quantity = quantity;
            this.price = price;
        }
        public String getProductId() {
            return productId;
        }
        public int getQuantity() {
            return quantity;
        }
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
        public double getPrice() {
            return price;
        }
        public void setPrice(double price) {
            this.price = price;
        }
    }

    public static class ShoppingCart {
        private String userId;
        private List<CartItem> items = new ArrayList<>();
        public ShoppingCart(String userId) {
            this.userId = userId;
        }
        public String getUserId() {
            return userId;
        }
        public List<CartItem> getItems() {
            return items;
        }
        public CartItem findItem(String productId) {
            return items.stream().filter(item -> item.getProductId().equals(productId)).findFirst().orElse(null);
        }
    }

    public interface ProductRepository {
        Optional<Product> findById(String id);
    }
    public interface CartRepository {
        Optional<ShoppingCart> findByUserId(String userId);
        ShoppingCart save(ShoppingCart cart);
    }
}