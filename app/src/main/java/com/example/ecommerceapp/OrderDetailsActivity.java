package com.example.ecommerceapp;

import static com.example.ecommerceapp.R.*;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class OrderDetailsActivity extends AppCompatActivity {

    private TextView orderIdHeader, orderIdText, customerNameText, shippingAddressText, orderAmountText, orderStatusText;
    private Spinner statusSpinner;
    private Button updateStatusButton;

    private FirebaseFirestore db;
    private DocumentReference orderRef;
    private String orderDocumentId;
    private Order currentOrder;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        // Initialize views
        orderIdHeader = findViewById(R.id.detail_order_id_header);
        orderIdText = findViewById(R.id.detail_order_id);
        customerNameText = findViewById(R.id.detail_customer_name);
        shippingAddressText = findViewById(R.id.detail_shipping_address);
        orderAmountText = findViewById(R.id.detail_order_amount);
        orderStatusText = findViewById(R.id.detail_order_status);
        statusSpinner = findViewById(R.id.status_spinner);
        updateStatusButton = findViewById(R.id.btn_update_status);

        db = FirebaseFirestore.getInstance();

        // Get the Order ID passed from the adapter
        orderDocumentId = getIntent().getStringExtra("ORDER_ID");
        if (orderDocumentId == null || orderDocumentId.isEmpty()) {
            Toast.makeText(this, "Error: Order ID not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Prepare the Firestore document reference
        orderRef = db.collection("orders").document(orderDocumentId);

        setupSpinner();
        loadOrderDetails();

        updateStatusButton.setOnClickListener(v -> updateOrderStatus());
    }

    private void setupSpinner() {
        // Define the possible statuses an admin can set
        List<String> statuses = Arrays.asList("Pending", "Processing", "Shipped", "Delivered", "Cancelled");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(adapter);
    }

    private void loadOrderDetails() {
        // Use a real-time listener to get data and reflect live changes
        orderRef.addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                Log.w("OrderDetailsActivity", "Listen failed.", e);
                Toast.makeText(OrderDetailsActivity.this, "Error loading order.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (snapshot != null && snapshot.exists()) {
                currentOrder = snapshot.toObject(Order.class);
                if (currentOrder != null) {
                    currentOrder.setDocumentId(snapshot.getId()); // Store the document ID in the object
                    populateUI();
                }
            } else {
                Log.d("OrderDetailsActivity", "No such document");
                Toast.makeText(OrderDetailsActivity.this, "Order not found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateUI() {
        orderIdHeader.setText("Order #" + currentOrder.getDocumentId());
        orderIdText.setText("Order ID: " + currentOrder.getDocumentId());
        customerNameText.setText("Customer: " + currentOrder.getCustomerName());
        shippingAddressText.setText("Address: " + currentOrder.getAddress());

        // THIS IS THE CORRECTED LINE
        orderAmountText.setText(String.format(Locale.getDefault(), "Amount: KES %.2f", currentOrder.getTotal()));


        String status = currentOrder.getPaymentStatus().toUpperCase();
        orderStatusText.setText("Status: " + status);
        updateStatusBadge(orderStatusText, status);

        // Set the spinner to the current status
        // THIS IS THE CORRECTED LINE
        if (currentOrder.getPaymentStatus() != null) {
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) statusSpinner.getAdapter();

            int position = adapter.getPosition(currentOrder.getPaymentStatus());
            statusSpinner.setSelection(position);
        }
    }

    private void updateOrderStatus() {
        String newStatus = statusSpinner.getSelectedItem().toString();


        if (newStatus.equals(currentOrder.getPaymentStatus())) {
            Toast.makeText(this, "Status is already set to " + newStatus, Toast.LENGTH_SHORT).show();
            return;
        }

        orderRef.update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(OrderDetailsActivity.this, "Order status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                    // The UI will update automatically because of the addSnapshotListener
                })
                .addOnFailureListener(e -> Toast.makeText(OrderDetailsActivity.this, "Failed to update status.", Toast.LENGTH_SHORT).show());
    }

    // Helper method to change badge color (you can copy this from your adapter)
    private void updateStatusBadge(TextView statusTextView, String status) {
        switch (status) {
            case "SHIPPED":
                statusTextView.setBackgroundResource(R.drawable.status_badge_shipped);
                break;
            case "DELIVERED":
            case "FULFILLED":
                statusTextView.setBackgroundResource(R.drawable.status_badge_delivered);
                break;
            case "PENDING":
            case "UNFULFILLED":
            default:
                statusTextView.setBackgroundResource(R.drawable.status_badge_pending);
                break;
        }
    }
}
