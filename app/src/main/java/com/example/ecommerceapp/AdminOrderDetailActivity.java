package com.example.ecommerceapp;import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrderDetailActivity extends AppCompatActivity {

    // UI Views
    private TextView tvOrderId, tvOrderDate, tvCustomerName, tvCustomerAddress, tvPaymentContact; // <-- Added tvPaymentContact
    private TextView tvSubtotal, tvDeliveryFee, tvTotal;
    private LinearLayout itemsContainer;

    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_detail);

        currentOrder = (Order) getIntent().getParcelableExtra("ORDER_DETAILS");

        if (currentOrder == null) {
            Toast.makeText(this, "Error: Order data not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initializeViews();
        populateOrderDetails();
        displayOrderItems();
    }

    private void initializeViews() {
        tvOrderId = findViewById(R.id.detail_order_id);
        tvOrderDate = findViewById(R.id.detail_order_date);
        tvCustomerName = findViewById(R.id.detail_customer_name);
        tvCustomerAddress = findViewById(R.id.detail_customer_address);
        tvPaymentContact = findViewById(R.id.detail_payment_contact); // <-- Initialize the new TextView
        tvSubtotal = findViewById(R.id.detail_subtotal);
        tvDeliveryFee = findViewById(R.id.detail_delivery_fee);
        tvTotal = findViewById(R.id.detail_total);
        itemsContainer = findViewById(R.id.items_container);
    }

    private void populateOrderDetails() {
        // Use a shortened ID for the title, but you can use the full one if you prefer
        String shortId = currentOrder.getDocumentId() != null ? currentOrder.getDocumentId().substring(0, 8) : "N/A";
        tvOrderId.setText("Order ID: " + shortId);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm a", Locale.getDefault());
        tvOrderDate.setText("Date: " + sdf.format(new Date(currentOrder.getTimestamp())));

        tvCustomerName.setText(currentOrder.getCustomerName());
        tvCustomerAddress.setText(currentOrder.getAddress());
        tvPaymentContact.setText(currentOrder.getPaymentContact()); // <-- Set the payment contact text

        tvSubtotal.setText(String.format(Locale.US, "KES %.2f", currentOrder.getSubtotal()));
        tvDeliveryFee.setText(String.format(Locale.US, "KES %.2f", currentOrder.getDeliveryFee()));
        tvTotal.setText(String.format(Locale.US, "KES %.2f", currentOrder.getTotal()));
    }

    private void displayOrderItems() {
        itemsContainer.removeAllViews();
        List<CartItem> items = currentOrder.getItems();
        if (items == null || items.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText("No items found in this order.");
            emptyView.setGravity(Gravity.CENTER);
            itemsContainer.addView(emptyView);
            return;
        }

        for (CartItem item : items) {
            LinearLayout itemRow = new LinearLayout(this);
            itemRow.setOrientation(LinearLayout.HORIZONTAL);
            itemRow.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            itemRow.setPadding(0, 8, 0, 8);

            TextView itemNameAndQty = new TextView(this);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            itemNameAndQty.setLayoutParams(nameParams);
            itemNameAndQty.setText(String.format(Locale.US, "%d x %s", item.getQuantity(), item.getName()));
            itemNameAndQty.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            itemNameAndQty.setTextSize(16f);

            TextView itemTotal = new TextView(this);
            itemTotal.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            itemTotal.setText(String.format(Locale.US, "KES %.2f", item.getTotalPrice()));
            itemTotal.setGravity(Gravity.END);
            itemTotal.setTextSize(16f);

            itemRow.addView(itemNameAndQty);
            itemRow.addView(itemTotal);
            itemsContainer.addView(itemRow);
        }
    }
}
