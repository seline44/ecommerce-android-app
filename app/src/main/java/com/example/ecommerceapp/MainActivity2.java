package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommerceapp.R;

import java.util.List;
import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {

    private LinearLayout cartItemsContainer;
    private TextView totalItemsText;
    private TextView subtotalText;
    private TextView editText;
    private boolean editMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // Initialize views
        cartItemsContainer = findViewById(R.id.cart_items_container);
        totalItemsText = findViewById(R.id.total_items_text);
        subtotalText = findViewById(R.id.subtotal_text);
        editText = findViewById(R.id.edit_text);

        // Set up "Continue shopping" click listener
        TextView continueShopping = findViewById(R.id.continue_shopping);
        continueShopping.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to Online Shop activity
                Intent intent = new Intent(MainActivity2.this, MainActivity.class);
                startActivity(intent);
                finish(); // Close current activity
            }
        });

        // Set up checkout button click listener
        LinearLayout checkoutButton = findViewById(R.id.checkout_button);
        checkoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Check if cart is not empty
                if (CartManager.getInstance().getCartItems().isEmpty()) {
                    Toast.makeText(MainActivity2.this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Navigate to Checkout activity
                Intent checkoutIntent = new Intent(MainActivity2.this, CheckoutActivity.class);
                startActivity(checkoutIntent);
            }
        });

        // Set up edit mode toggle
        editText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editMode = !editMode;
                editText.setText(editMode ? "Done" : "Edit");
                refreshCartItems();
            }
        });

        // Load cart items
        refreshCartItems();
    }

    private void refreshCartItems() {
        // Clear existing items
        cartItemsContainer.removeAllViews();

        List<CartItem> cartItems = CartManager.getInstance().getCartItems();

        if (cartItems.isEmpty()) {
            // Show empty cart message
            TextView emptyText = new TextView(this);
            emptyText.setText("Your cart is empty");
            emptyText.setTextSize(16f);
            emptyText.setTextColor(0xFF666666);
            emptyText.setPadding(0, 32, 0, 32);
            emptyText.setGravity(View.TEXT_ALIGNMENT_CENTER);
            cartItemsContainer.addView(emptyText);
        } else {
            // Add cart items dynamically
            for (CartItem item : cartItems) {
                addCartItemView(item);
            }
        }

        // Update totals
        updateTotals();
    }

    private void addCartItemView(final CartItem item) {
        // Inflate cart item layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View itemView = inflater.inflate(R.layout.cart_item_layout, cartItemsContainer, false);

        // Set item details
        TextView itemName = itemView.findViewById(R.id.item_name);
        TextView itemDescription = itemView.findViewById(R.id.item_description);
        TextView itemPrice = itemView.findViewById(R.id.item_price);
        TextView itemQuantity = itemView.findViewById(R.id.item_quantity);
        ImageView itemImage = itemView.findViewById(R.id.item_image); // ImageView reference
        Button removeButton = itemView.findViewById(R.id.remove_button);
        Button increaseButton = itemView.findViewById(R.id.increase_button);
        Button decreaseButton = itemView.findViewById(R.id.decrease_button);

        itemName.setText(item.getName());
        itemDescription.setText(item.getDescription());
        itemPrice.setText(String.format(Locale.US, "KSh%.2f", item.getPrice()));
        itemQuantity.setText(String.valueOf(item.getQuantity()));

        // Set the image resource - THIS IS THE KEY LINE
        itemImage.setImageResource(item.getImageResId());

        // Show/hide remove button based on edit mode
        if (editMode) {
            removeButton.setVisibility(View.VISIBLE);
            increaseButton.setVisibility(View.GONE);
            decreaseButton.setVisibility(View.GONE);
        } else {
            removeButton.setVisibility(View.GONE);
            increaseButton.setVisibility(View.VISIBLE);
            decreaseButton.setVisibility(View.VISIBLE);
        }

        // Set up remove button
        removeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CartManager.getInstance().removeItem(item.getName());
                refreshCartItems();
                Toast.makeText(MainActivity2.this, item.getName() + " removed from cart", Toast.LENGTH_SHORT).show();
            }
        });

        // Set up increase quantity button
        increaseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CartManager.getInstance().updateQuantity(item.getName(), item.getQuantity() + 1);
                refreshCartItems();
            }
        });

        // Set up decrease quantity button
        decreaseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (item.getQuantity() > 1) {
                    CartManager.getInstance().updateQuantity(item.getName(), item.getQuantity() - 1);
                    refreshCartItems();
                } else {
                    CartManager.getInstance().removeItem(item.getName());
                    refreshCartItems();
                    Toast.makeText(MainActivity2.this, item.getName() + " removed from cart", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Add item view to container
        cartItemsContainer.addView(itemView);
    }

    private void updateTotals() {
        int totalItems = CartManager.getInstance().getTotalItems();
        double subtotal = CartManager.getInstance().getTotalPrice();

        totalItemsText.setText(totalItems + " item" + (totalItems != 1 ? "s" : ""));
        subtotalText.setText(String.format(Locale.US, "KSh%.2f", subtotal));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCartItems();
    }
}