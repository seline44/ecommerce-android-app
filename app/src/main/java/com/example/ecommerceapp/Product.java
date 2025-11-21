package com.example.ecommerceapp;



public class Product {
    String name;
    String desc;
    double price;
    int imageResId;

    public Product(String name, String desc, double price, int imageResId) {
        this.name = name;
        this.desc = desc;
        this.price = price;
        this.imageResId = imageResId;
    }
}

