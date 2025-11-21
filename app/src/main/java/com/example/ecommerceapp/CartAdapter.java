package com.example.ecommerceapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * This adapter binds the list of CartItem objects to the RecyclerView
 * in the CartFragment, using the custom cart_item_row.xml layout.
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final List<CartItem> cartItems;
    private final Context context;

    public CartAdapter(List<CartItem> cartItems, Context context) {
        this.cartItems = cartItems;
        this.context = context;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate your custom row layout file
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.cart_item_row, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        // Get the data for the current item
        CartItem currentItem = cartItems.get(position);

        // Bind the data to the views in the ViewHolder
        holder.itemImage.setImageResource(currentItem.getImageResId());
        holder.itemName.setText(currentItem.getName());
        holder.itemDescription.setText(currentItem.getDescription());

        // Format the currency for Kenyan Shillings (KSh)
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "KE"));
        currencyFormat.setMaximumFractionDigits(2); // Optional: ensure two decimal places
        holder.itemPrice.setText(currencyFormat.format(currentItem.getPrice()));

        // Set the quantity text
        holder.itemQuantity.setText("Qty: " + currentItem.getQuantity());
    }

    @Override
    public int getItemCount() {
        return cartItems != null ? cartItems.size() : 0;
    }


    /**
     * The ViewHolder class holds references to the views for a single row.
     * This avoids repetitive calls to findViewById().
     */
    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView itemName;
        TextView itemDescription;
        TextView itemPrice;
        TextView itemQuantity;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find all the views from cart_item_row.xml
            itemImage = itemView.findViewById(R.id.cart_item_image);
            itemName = itemView.findViewById(R.id.cart_item_name);
            itemDescription = itemView.findViewById(R.id.cart_item_description);
            itemPrice = itemView.findViewById(R.id.cart_item_price);
            itemQuantity = itemView.findViewById(R.id.cart_item_quantity);
        }
    }
}
