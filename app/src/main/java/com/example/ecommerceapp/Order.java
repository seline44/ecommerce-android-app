package com.example.ecommerceapp;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Order implements Parcelable {
    private String documentId;
    private String userId;
    private String customerName;
    private String address;
    private String paymentContact; // <-- 1. ADD THE NEW FIELD
    private List<CartItem> items;
    private double subtotal;
    private double deliveryFee;
    private double total;
    private String paymentStatus;
    private long timestamp;

    public Order() {
        // Default constructor for Firestore
    }

    public Order(String userId, String customerName, String address, String paymentContact, // <-- 2. ADD TO CONSTRUCTOR
                 List<CartItem> items, double subtotal, double deliveryFee, double total, String paymentStatus) {
        this.documentId = UUID.randomUUID().toString();
        this.userId = userId;
        this.customerName = customerName;
        this.address = address;
        this.paymentContact = paymentContact; // <-- 3. ASSIGN IN CONSTRUCTOR
        this.items = items;
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.total = total;
        this.paymentStatus = paymentStatus;
        this.timestamp = System.currentTimeMillis();
    }

    // --- Parcelable Implementation (CRITICAL PART) ---

    protected Order(Parcel in) {
        documentId = in.readString();
        userId = in.readString();
        customerName = in.readString();
        address = in.readString();
        paymentContact = in.readString(); // <-- 4. READ FROM PARCEL
        items = in.createTypedArrayList(CartItem.CREATOR);
        subtotal = in.readDouble();
        deliveryFee = in.readDouble();
        total = in.readDouble();
        paymentStatus = in.readString();
        timestamp = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(documentId);
        dest.writeString(userId);
        dest.writeString(customerName);
        dest.writeString(address);
        dest.writeString(paymentContact); // <-- 5. WRITE TO PARCEL
        dest.writeTypedList(items);
        dest.writeDouble(subtotal);
        dest.writeDouble(deliveryFee);
        dest.writeDouble(total);
        dest.writeString(paymentStatus);
        dest.writeLong(timestamp);
    }

    public static final Creator<Order> CREATOR = new Creator<Order>() {
        @Override
        public Order createFromParcel(Parcel in) {
            return new Order(in);
        }
        @Override
        public Order[] newArray(int size) {
            return new Order[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    // --- Getters and Setters ---

    // (All other getters and setters remain the same)

    public String getPaymentContact() { // <-- 6. ADD GETTER
        return paymentContact;
    }

    public void setPaymentContact(String paymentContact) { // <-- 7. ADD SETTER
        this.paymentContact = paymentContact;
    }

    // ... (rest of your getters and setters like getDocumentId, getUserId, etc.)
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
