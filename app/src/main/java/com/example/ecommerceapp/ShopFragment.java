package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

public class ShopFragment extends Fragment {

    private List<Product> productList = new ArrayList<>();
    private View rootView; // Store the root view to use for findViewById

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout and store the root view
        rootView = inflater.inflate(R.layout.fragment_shop, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // All the logic from your old MainActivity now lives here.
        initProducts();
        setupAddToCartButtons();
        setupProductImageClicks();
        setupSearch();
    }

    // --- All methods below were moved from MainActivity ---

    private void initProducts() {
        productList.add(new Product("iPhone 12", "Latest iPhone model", 102000.00, R.drawable.iphone12));
        productList.add(new Product("Noodle Yellow Tshirt", "Yellow colored tshirt", 9200.00, R.drawable.noodleyeloow));
        productList.add(new Product("Apple Watch", "Smart watch from Apple", 52700.00, R.drawable.applewatch));
        // ... add other products
    }

    private void setupAddToCartButtons() {
        // Use rootView.findViewById because we are in a Fragment
        AppCompatButton btnIphone = rootView.findViewById(R.id.btn_iphone);
        btnIphone.setOnClickListener(v -> addItemToCart("iPhone 12", "Latest iPhone model", 102000.00, R.drawable.iphone12));

        AppCompatButton btnNoodle = rootView.findViewById(R.id.btn_noodle);
        btnNoodle.setOnClickListener(v -> addItemToCart("Noodle Yellow Tshirt", "Yellow colored tshirt", 9200.00, R.drawable.noodleyeloow));

        AppCompatButton btnWatch = rootView.findViewById(R.id.btn_watch);
        btnWatch.setOnClickListener(v -> addItemToCart("Apple Watch", "Smart watch from Apple", 52700.00, R.drawable.applewatch));

        AppCompatButton btnShoes = rootView.findViewById(R.id.btn_shoes);
        btnShoes.setOnClickListener(v -> addItemToCart("Men Shoes", "Stylish men's shoes", 60000.00, R.drawable.menshoes));

        AppCompatButton btnHonda = rootView.findViewById(R.id.btn_honda);
        btnHonda.setOnClickListener(v -> addItemToCart("Honda Blue Jacket", "Blue Honda jacket", 9200.00, R.drawable.hondablue));

        AppCompatButton btnSamsung = rootView.findViewById(R.id.btn_samsung);
        btnSamsung.setOnClickListener(v -> addItemToCart("Samsung Galaxy s22 ultra", "Latest Samsung smartphone", 79900.00, R.drawable.samsung22ultra));
    }

    private void addItemToCart(String name, String description, double price, int imageResId) {
        CartItem item = new CartItem(name, description, price, 1, imageResId);
        CartManager.getInstance().addItem(item);
        // Use getContext() in a Fragment to show a Toast
        Toast.makeText(getContext(), name + " successfully added to the cart", Toast.LENGTH_SHORT).show();
    }

    private void setupProductImageClicks() {
        ImageView imgIphone = rootView.findViewById(R.id.iphone_image);
        imgIphone.setOnClickListener(v -> openProductDetails("iPhone 12", "Latest iPhone model", 102000.00, R.drawable.iphone12));
        // ... set up other image clicks using rootView.findViewById ...
    }

    private void openProductDetails(String name, String desc, double price, int imageResId) {
        // Use getActivity() to get the context for an Intent
        Intent intent = new Intent(getActivity(), ProductDetailsActivity.class);
        intent.putExtra(ProductDetailsActivity.EXTRA_NAME, name);
        intent.putExtra(ProductDetailsActivity.EXTRA_DESC, desc);
        intent.putExtra(ProductDetailsActivity.EXTRA_PRICE, price);
        intent.putExtra(ProductDetailsActivity.EXTRA_IMAGE, imageResId);
        startActivity(intent);
    }

    private void setupSearch() {
        SearchView searchView = rootView.findViewById(R.id.search_view);
        // You'll need to add a SearchView with this ID to your fragment_shop.xml
        // ... search listener code ...
    }

    // You would also move the filterProducts() method here
}
