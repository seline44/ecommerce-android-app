package com.example.ecommerceapp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartManager {

    private static CartManager instance;
    private final Map<String, CartItem> cart = new LinkedHashMap<>();

    private CartManager() {
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public void addItem(CartItem item) {
        if (cart.containsKey(item.getName())) {
            CartItem existingItem = cart.get(item.getName());
            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
            }
        } else {
            cart.put(item.getName(), item);
        }
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(cart.values());
    }

    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : cart.values()) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public void clearCart() {
        cart.clear();
    }

    public List<CartItem> getCartItemsForOrder() {
        List<CartItem> orderCopy = new ArrayList<>();
        for (CartItem item : cart.values()) {
            orderCopy.add(new CartItem(
                    item.getName(),
                    item.getDescription(),
                    item.getPrice(),
                    item.getQuantity(),
                    item.getImageResId()
            ));
        }
        return orderCopy;
    }


    public void removeItem(String itemName) {
        if (itemName != null) {
            cart.remove(itemName);
        }
    }

    public void decreaseItemQuantity(String itemName) {
        if (itemName != null && cart.containsKey(itemName)) {
            CartItem existingItem = cart.get(itemName);
            if (existingItem != null) {
                int newQuantity = existingItem.getQuantity() - 1;
                if (newQuantity <= 0) {
                    cart.remove(itemName);
                } else {
                    existingItem.setQuantity(newQuantity);
                }
            }
        }
    }

    public void updateQuantity(String itemName, int newQuantity) {
        if (itemName != null && cart.containsKey(itemName)) {
            if (newQuantity <= 0) {
                cart.remove(itemName);
            } else {
                CartItem existingItem = cart.get(itemName);
                if (existingItem != null) {
                    existingItem.setQuantity(newQuantity);
                }
            }
        }
    }


    public int getTotalItems() {
        int totalItemCount = 0;
        for (CartItem item : cart.values()) {

            totalItemCount += item.getQuantity();
        }
        return totalItemCount;
    }
}
