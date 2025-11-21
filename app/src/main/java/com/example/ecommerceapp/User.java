package com.example.ecommerceapp;

import java.io.Serializable;

// This class defines what a "User" is in your app.
public class User implements Serializable {

    // --- 1. Add the private field for the role ---
    private String name;
    private String email;
    private String role; // This field holds the user's role (e.g., "Admin", "User")

    // Required empty public constructor for Firebase/Firestore to work correctly
    public User() {
    }

    // Optional: A constructor to easily create new users
    public User(String name, String email, String role) {
        this.name = name;
        this.email = email;
        this.role = role;
    }



    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
