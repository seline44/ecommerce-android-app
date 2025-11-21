package com.example.ecommerceapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    // UI Components
    private RecyclerView orderHistoryRecyclerView;
    private ProgressBar progressBar;
    private TextView tvEmptyHistory;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    // RecyclerView Components
    private OrderHistoryAdapter orderAdapter;
    private final List<Order> orderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // This requires a layout file named 'activity_order_history.xml'
        setContentView(R.layout.activity_order_history);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Initialize UI Views from your XML layout
        // Make sure your XML has these IDs
        orderHistoryRecyclerView = findViewById(R.id.order_history_recycler_view);
        progressBar = findViewById(R.id.progress_bar_history);
        tvEmptyHistory = findViewById(R.id.tv_empty_history);

        // Setup the RecyclerView
        setupRecyclerView();

        // Fetch the order history from the correct place: Firestore
        fetchOrderHistoryFromFirestore();
    }

    private void setupRecyclerView() {
        // You will need to create this OrderHistoryAdapter class.
        // It will be very similar to your AdminOrderAdapter.
        orderAdapter = new OrderHistoryAdapter(this, orderList);
        orderHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        orderHistoryRecyclerView.setAdapter(orderAdapter);
    }

    private void fetchOrderHistoryFromFirestore() {
        // Show a loading indicator and hide other views
        progressBar.setVisibility(View.VISIBLE);
        orderHistoryRecyclerView.setVisibility(View.GONE);
        tvEmptyHistory.setVisibility(View.GONE);

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please log in to see your order history.", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            tvEmptyHistory.setText("Please log in to continue.");
            tvEmptyHistory.setVisibility(View.VISIBLE);
            return;
        }

        // This is the correct logic:
        // 1. Go to the "orders" collection.
        // 2. Find documents where the "userId" field matches the current user's ID.
        // 3. Order them by date, newest first.
        db.collection("orders")
                .whereEqualTo("userId", currentUser.getUid())
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    // Hide the loading indicator
                    progressBar.setVisibility(View.GONE);

                    if (task.isSuccessful()) {
                        orderList.clear(); // Clear old data

                        // Loop through each document found
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Convert the document into an Order object
                            Order order = document.toObject(Order.class);
                            order.setDocumentId(document.getId()); // Important: Save the document ID
                            orderList.add(order);
                        }

                        if (orderList.isEmpty()) {
                            // If no orders were found, show the "empty" message
                            tvEmptyHistory.setVisibility(View.VISIBLE);
                        } else {
                            // If orders were found, show the list
                            orderHistoryRecyclerView.setVisibility(View.VISIBLE);
                            orderAdapter.notifyDataSetChanged(); // Tell the adapter to refresh
                        }
                    } else {
                        // If there was an error, show a failure message
                        Toast.makeText(OrderHistoryActivity.this, "Failed to load order history.", Toast.LENGTH_SHORT).show();
                        tvEmptyHistory.setText("Error loading history.");
                        tvEmptyHistory.setVisibility(View.VISIBLE);
                    }
                });
    }
}
