package com.example.ecommerceapp;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip; // Import the Chip class

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Corrected class name to OrderHistoryAdapter
public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder> {

    private final Context context;
    private final List<Order> orderList;

    public OrderHistoryAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Ensure this is the correct layout file you want to use.
        // If your history has a different layout, change R.layout.item_admin_order here.
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        if (order == null) {
            return;
        }

        // --- Populate the views using the correct ViewHolder variables ---
        holder.orderId.setText("Order #" + order.getDocumentId());
        holder.customerName.setText("Customer: " + order.getCustomerName()); // Assuming customer name should be shown
        holder.orderAmount.setText(String.format(Locale.getDefault(), "KES %.2f", order.getTotal()));

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
        holder.orderTimestamp.setText(sdf.format(new Date(order.getTimestamp())));

        // Correctly handle the status Chip
        String status = (order.getPaymentStatus() == null || order.getPaymentStatus().isEmpty())
                ? "PENDING"
                : order.getPaymentStatus().toUpperCase();

        holder.statusChip.setText(status);
        updateStatusChip(holder.statusChip, status);

        // --- Click listener to open the detail activity ---
        // Make sure this is the correct detail activity you want to open from history
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AdminOrderDetailActivity.class);
            intent.putExtra("ORDER_DETAILS", order);
            context.startActivity(intent);
        });
    }

    // This method now correctly updates a Chip, not a TextView
    private void updateStatusChip(Chip statusChip, String status) {
        int backgroundColor;
        int textColor;

        switch (status) {
            case "SHIPPED":
                backgroundColor = R.color.status_shipped;
                textColor = R.color.status_shipped_text;
                break;
            case "DELIVERED":
            case "COMPLETED":
            case "FULFILLED":
                backgroundColor = R.color.status_completed_background;
                textColor = R.color.status_cancelled_text;
                break;
            case "CANCELED":
                backgroundColor = R.color.status_cancelled_background;
                textColor = R.color.status_cancelled_text;
                break;
            default: // PENDING or UNFULFILLED
                backgroundColor = R.color.status_pending_background;
                textColor = R.color.status_pending_text;
                break;
        }

        statusChip.setChipBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(context, backgroundColor)));
        statusChip.setTextColor(ContextCompat.getColor(context, textColor));
    }


    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }

    /**
     * ViewHolder holds references to the views in "item_admin_order.xml".
     * This version is now fully corrected to match your XML layout.
     */
    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        // Variable names match the view types and IDs
        TextView orderId, orderTimestamp, customerName, orderAmount;
        Chip statusChip;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            // --- THIS IS THE CORRECTED CODE ---
            // Use the correct IDs from your XML layout (e.g., item_admin_order.xml)
            orderId = itemView.findViewById(R.id.text_order_id);
            orderTimestamp = itemView.findViewById(R.id.text_date_time);
            customerName = itemView.findViewById(R.id.text_customer_name);
            orderAmount = itemView.findViewById(R.id.text_amount);
            statusChip = itemView.findViewById(R.id.chip_status);
        }
    }
}
