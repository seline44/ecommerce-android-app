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
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {

    private final Context context;
    private final List<Order> orderList;

    public AdminOrderAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the new XML layout file: 'item_admin_order.xml'
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        if (order == null) {
            return; // Defensive check
        }

        // --- BIND DATA TO THE NEW VIEWS ---

        // 1. Set Order ID
        holder.orderId.setText("Order #" + order.getDocumentId());

        // 2. Set Customer Name
        holder.customerName.setText("Customer: " + order.getCustomerName());

        // 3. Set Total Amount
        holder.orderAmount.setText(String.format(Locale.getDefault(), "KES %.2f", order.getTotal()));

        // 4. Format and display the timestamp
        if (order.getTimestamp() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            holder.orderTimestamp.setText(sdf.format(new Date(order.getTimestamp())));
        } else {
            holder.orderTimestamp.setText("No date");
        }

        // 5. Handle the status Chip
        String status = (order.getPaymentStatus() == null || order.getPaymentStatus().isEmpty())
                ? "PENDING"
                : order.getPaymentStatus().toUpperCase();

        holder.statusChip.setText(status);
        updateStatusChip(holder.statusChip, status);


        // --- CLICK LISTENER TO OPEN DETAIL ACTIVITY ---
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AdminOrderDetailActivity.class);
            // Pass the entire 'Order' object. Ensure your Order class implements Parcelable.
            intent.putExtra("ORDER_DETAILS", order);
            context.startActivity(intent);
        });
    }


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
                backgroundColor = R.color.status_completed_text;
                textColor = R.color.status_completed_text;
                break;
            case "CANCELED":
                backgroundColor = R.color.status_cancelled_background;
                textColor = R.color.status_cancelled_text;
                break;
            case "PENDING":
            case "UNFULFILLED":
            default:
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
     * The ViewHolder class that links the XML views to Java variables.
     * These IDs now match the new 'item_admin_order.xml' layout.
     */
    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderId, orderTimestamp, customerName, orderAmount;
        Chip statusChip; // Changed from TextView to Chip

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            // Use the new IDs from the provided XML
            orderId = itemView.findViewById(R.id.text_order_id);
            orderTimestamp = itemView.findViewById(R.id.text_date_time);
            customerName = itemView.findViewById(R.id.text_customer_name);
            orderAmount = itemView.findViewById(R.id.text_amount);
            statusChip = itemView.findViewById(R.id.chip_status);
        }
    }
}
