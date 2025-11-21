package com.example.ecommerceapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// Make sure it extends androidx.fragment.app.Fragment
public class OrderFragment extends Fragment {

    private static final String TAG = "OrderFragment";

    private RecyclerView ordersRecyclerView;
    private AdminOrderAdapter adapter;
    private List<Order> orderList;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment.
        // This requires a file named 'fragment_orders.xml' in your res/layout folder.
        return inflater.inflate(R.layout.fragment_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // All the logic for this screen goes here.
        db = FirebaseFirestore.getInstance();

        // Find the RecyclerView within the fragment's inflated view
        ordersRecyclerView = view.findViewById(R.id.ordersRecyclerView);

        orderList = new ArrayList<>();
        // 'requireContext()' is the correct way to get context in a Fragment
        adapter = new AdminOrderAdapter(requireContext(), orderList);

        // Set up the RecyclerView
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        ordersRecyclerView.setAdapter(adapter);

        // Fetch the order data from Firestore
        fetchOrders();
    }

    private void fetchOrders() {
        db.collection("orders")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Listen failed.", error);
                        return;
                    }
                    if (value != null) {
                        orderList.clear(); // Clear old data
                        for (QueryDocumentSnapshot doc : value) {
                            if (doc.exists()) {
                                Order order = doc.toObject(Order.class);
                                order.setDocumentId(doc.getId()); // Store the document ID
                                orderList.add(order);
                            }
                        }
                        adapter.notifyDataSetChanged(); // Refresh the list
                    }
                });
    }
}
