package com.example.ecommerceapp;

import android.content.Intent; // <<< 1. ADD THIS IMPORT
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {

    private RecyclerView cartRecyclerView;
    private CartAdapter cartAdapter;
    private TextView totalItemsTextView;
    private TextView subtotalTextView;
    private LinearLayout checkoutButton;
    private List<CartItem> cartItems;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        cartItems = CartManager.getInstance().getCartItems();
        setupRecyclerView();
        setupClickListeners(); // This method now contains the fix
        updateCartSummary();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshCartData();
    }

    private void initializeViews(View view) {
        cartRecyclerView = view.findViewById(R.id.cart_recycler_view);
        totalItemsTextView = view.findViewById(R.id.total_items_text);
        subtotalTextView = view.findViewById(R.id.subtotal_text);
        checkoutButton = view.findViewById(R.id.checkout_button);
    }

    /**
     * Sets up click listeners for the interactive elements on the screen.
     */
    private void setupClickListeners() {
        checkoutButton.setOnClickListener(v -> {
            // First, check if the cart is empty before proceeding.
            if (CartManager.getInstance().getTotalItems() == 0) {
                Toast.makeText(getContext(), "Your cart is empty!", Toast.LENGTH_SHORT).show();
            } else {
                // --- THIS IS THE FIX ---
                // Instead of showing a Toast, create an Intent to start CheckoutActivity.
                // getActivity() is used to get the context needed to start a new activity from a fragment.
                Intent intent = new Intent(getActivity(), CheckoutActivity.class);
                startActivity(intent);
                // --- END OF FIX ---
            }
        });
    }

    private void setupRecyclerView() {
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cartAdapter = new CartAdapter(cartItems, getContext());
        cartRecyclerView.setAdapter(cartAdapter);
    }

    private void updateCartSummary() {
        int totalItems = CartManager.getInstance().getTotalItems();
        double subtotal = CartManager.getInstance().getTotalPrice();

        if (totalItems == 1) {
            totalItemsTextView.setText("1 item");
        } else {
            totalItemsTextView.setText(totalItems + " items");
        }

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "KE"));
        subtotalTextView.setText(currencyFormat.format(subtotal));
    }

    private void refreshCartData() {
        List<CartItem> latestCartItems = CartManager.getInstance().getCartItems();
        if (cartItems != null) {
            cartItems.clear();
            cartItems.addAll(latestCartItems);
        }
        if (cartAdapter != null) {
            cartAdapter.notifyDataSetChanged();
        }
        updateCartSummary();
    }
}
