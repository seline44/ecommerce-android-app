package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class CheckoutActivity extends AppCompatActivity {

    private static final double DELIVERY_FEE = 200.00;
    private static final String TAG = "CheckoutActivity"; // For logging

    // --- UI Views ---
    private EditText etAddress;
    private EditText etPhone;
    private Button btnSubmit;
    private LinearLayout itemsListContainer;
    private TextView tvSubtotal, tvTotal, tvOrderDate, tvDeliveryFee;

    // --- Firebase instances ---
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    // --- Member variables to hold order data ---
    private double totalAmount;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        etAddress = findViewById(R.id.et_address);
        etPhone = findViewById(R.id.et_phone);
        btnSubmit = findViewById(R.id.btn_submit);
        itemsListContainer = findViewById(R.id.items_list_container);
        tvSubtotal = findViewById(R.id.tv_subtotal);
        tvTotal = findViewById(R.id.tv_total);
        tvOrderDate = findViewById(R.id.tv_order_date);
        tvDeliveryFee = findViewById(R.id.tv_delivery_fee);

        tvDeliveryFee.setText(String.format(Locale.US, "KSh %.2f", DELIVERY_FEE));
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        tvOrderDate.setText("Date: " + currentDate);

        displayOrderSummary();

        // **MODIFIED:** The button now calls startPaymentProcess, not submitOrderToFirestore
        btnSubmit.setOnClickListener(v -> startPaymentProcess());
    }

    private void displayOrderSummary() {
        CartManager cartManager = CartManager.getInstance();
        itemsListContainer.removeAllViews();
        List<CartItem> cartItems = cartManager.getCartItems();

        if (cartItems.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("Your cart is empty.");
            emptyText.setGravity(Gravity.CENTER);
            itemsListContainer.addView(emptyText);
            btnSubmit.setEnabled(false);
            btnSubmit.setText("CART IS EMPTY");
            return;
        }

        btnSubmit.setEnabled(true);
        double subtotal = cartManager.getTotalPrice();
        totalAmount = subtotal + DELIVERY_FEE; // Set the member variable

        for (CartItem item : cartItems) {
            LinearLayout itemRow = new LinearLayout(this);
            itemRow.setOrientation(LinearLayout.HORIZONTAL);
            itemRow.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            itemRow.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4));

            TextView itemName = new TextView(this);
            itemName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2.0f));
            itemName.setText(item.getName());
            itemName.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            itemName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);

            TextView itemQty = new TextView(this);
            itemQty.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
            itemQty.setText(String.valueOf(item.getQuantity()));
            itemQty.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            itemQty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            itemQty.setGravity(Gravity.CENTER);

            TextView itemPrice = new TextView(this);
            itemPrice.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
            itemPrice.setText(String.format(Locale.US, "%.2f", item.getTotalPrice()));
            itemPrice.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            itemPrice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            itemPrice.setGravity(Gravity.END);

            itemRow.addView(itemName);
            itemRow.addView(itemQty);
            itemRow.addView(itemPrice);
            itemsListContainer.addView(itemRow);
        }

        tvSubtotal.setText(String.format(Locale.US, "KSh %.2f", subtotal));
        tvTotal.setText(String.format(Locale.US, "KSh %.2f", totalAmount));
        btnSubmit.setText(String.format(Locale.US, "PAY KSh %.2f VIA MPESA", totalAmount));
    }

    /**
     * **NEW METHOD**
     * Step 1 of the process: Validates input and starts the M-Pesa STK push.
     */
    private void startPaymentProcess() {
        String address = etAddress.getText().toString().trim();
        String paymentContact = etPhone.getText().toString().trim();

        // --- Input Validation ---
        if (paymentContact.isEmpty()) {
            etPhone.setError("Payment phone number is required");
            etPhone.requestFocus();
            return;
        }
        // Basic validation for Safaricom number format
        if (!paymentContact.startsWith("254") || paymentContact.length() != 12) {
            etPhone.setError("Format must be 254XXXXXXXXX");
            etPhone.requestFocus();
            return;
        }
        if (address.isEmpty()) {
            etAddress.setError("Delivery address is required");
            etAddress.requestFocus();
            return;
        }
        // --- End Validation ---

        // Generate a unique order ID for this transaction
        orderId = UUID.randomUUID().toString();

        // Start the M-Pesa payment process
        initiateStkPush(totalAmount, paymentContact, orderId);
    }

    /**
     * **NEW METHOD**
     * Step 2: Makes the network request to your backend server to trigger the STK push.
     */
    private void initiateStkPush(double amount, String phone, String orderId) {
        btnSubmit.setEnabled(false);
        btnSubmit.setText("SENDING REQUEST...");

        // **THIS IS YOUR BACKEND URL**
        String YOUR_BACKEND_URL = "https://nonascendent-glumpily-adam.ngrok-free.dev/api/stkpush";

        RequestQueue queue = Volley.newRequestQueue(this);
        JSONObject requestPayload = new JSONObject();
        try {
            // Amount must be an integer for the API, so we cast it.
            requestPayload.put("amount", (int) amount);
            requestPayload.put("phone", phone);
            requestPayload.put("orderId", orderId);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creating payment request.", Toast.LENGTH_SHORT).show();
            btnSubmit.setEnabled(true);
            btnSubmit.setText(String.format(Locale.US, "PAY KSh %.2f VIA MPESA", totalAmount));
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, YOUR_BACKEND_URL, requestPayload,
                response -> {
                    // This is called when your backend successfully talks to Safaricom
                    Log.d(TAG, "STK Push initiated successfully: " + response.toString());
                    Toast.makeText(CheckoutActivity.this, "STK push sent! Please enter your PIN.", Toast.LENGTH_LONG).show();
                    btnSubmit.setText("AWAITING PAYMENT...");
                    // At this point, we assume the user will complete the payment.
                    // We can now save the order to Firestore.
                    submitOrderToFirestore();
                },
                error -> {
                    // This is called if your backend or ngrok is down, or there's another error
                    Log.e(TAG, "Volley Error: " + error.toString());
                    String errorMessage = "Payment initiation failed. Please try again.";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String responseBody = new String(error.networkResponse.data);
                            JSONObject data = new JSONObject(responseBody);
                            errorMessage = data.optString("message", errorMessage);
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing volley error response", e);
                        }
                    }
                    Toast.makeText(CheckoutActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    btnSubmit.setEnabled(true);
                    btnSubmit.setText(String.format(Locale.US, "PAY KSh %.2f VIA MPESA", totalAmount));
                }
        );

        queue.add(jsonObjectRequest);
    }

    /**
     * **MODIFIED METHOD**
     * Step 3: This method now saves the order to Firestore AFTER the STK push is initiated.
     */
    private void submitOrderToFirestore() {
        FirebaseUser currentUser = auth.getCurrentUser();
        CartManager cartManager = CartManager.getInstance();

        if (currentUser == null) {
            // This check is a safeguard
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        String address = etAddress.getText().toString().trim();
        String paymentContact = etPhone.getText().toString().trim();
        double subtotal = cartManager.getTotalPrice();
        String customerName = currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()
                ? currentUser.getDisplayName() : "Unknown User";

        // Create the Order object
        Order newOrder = new Order(
                currentUser.getUid(),
                customerName,
                address,
                paymentContact,
                cartManager.getCartItemsForOrder(),
                subtotal,
                DELIVERY_FEE,
                totalAmount,
                "Pending Payment" // Set initial status to Pending Payment
        );

        // We use the generated orderId from startPaymentProcess() to save in Firestore
        db.collection("orders").document(orderId) // Using our own ID
                .set(newOrder)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Order successfully saved to Firestore with ID: " + orderId);
                    // The user will be redirected after the callback is handled,
                    // or you can redirect them here with a success message.
                    cartManager.clearCart();
                    Intent intent = new Intent(CheckoutActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                    Toast.makeText(CheckoutActivity.this, "Order placed! Awaiting payment confirmation.", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Firestore Error: ", e);
                    // This is a critical error, as the payment was initiated but order failed to save.
                    // The corrected line with the 'i' added back
                    Toast.makeText(CheckoutActivity.this, "CRITICAL: Payment initiated but order save failed. Contact support.", Toast.LENGTH_LONG).show();
                });
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
