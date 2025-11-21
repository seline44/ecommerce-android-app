package com.example.ecommerceapp;import android.os.Parcel;
import android.os.Parcelable;

public class CartItem implements Parcelable {

    private String name;
    private String description;
    private double price;
    private int quantity;
    private double totalPrice;
    private int imageResId;

    // 1. No-argument constructor (still needed for Firestore)
    public CartItem() {}

    // --- 2. THIS IS THE NEW CONSTRUCTOR YOU NEED TO ADD ---
    /**
     * A constructor to create a CartItem with all its properties.
     * This is what CartManager.java is trying to call.
     */
    public CartItem(String name, String description, double price, int quantity, int imageResId) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.imageResId = imageResId;
        this.totalPrice = price * quantity; // Calculate total price upon creation
    }

    // --- End of new constructor ---


    // 3. Parcelable constructor (still needed for passing between activities)
    protected CartItem(Parcel in) {
        name = in.readString();
        description = in.readString();
        price = in.readDouble();
        quantity = in.readInt();
        totalPrice = in.readDouble();
        imageResId = in.readInt();
    }

    // (The rest of your Parcelable implementation and getters/setters remain the same)

    public static final Creator<CartItem> CREATOR = new Creator<CartItem>() {
        @Override
        public CartItem createFromParcel(Parcel in) {
            return new CartItem(in);
        }

        @Override
        public CartItem[] newArray(int size) {
            return new CartItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeString(description);
        dest.writeDouble(price);
        dest.writeInt(quantity);
        dest.writeDouble(totalPrice);
        dest.writeInt(imageResId);
    }

    // --- Getters and Setters ---
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
}
