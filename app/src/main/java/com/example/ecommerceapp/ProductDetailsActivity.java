package com.example.ecommerceapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProductDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "product_name";
    public static final String EXTRA_DESC = "product_desc";
    public static final String EXTRA_PRICE = "product_price";
    public static final String EXTRA_IMAGE = "product_image";
    public static final String EXTRA_COLORS = "product_colors";
    public static final String EXTRA_SIZES = "product_sizes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        ImageView imageView = findViewById(R.id.product_image);
        TextView nameView = findViewById(R.id.product_name);
        TextView descView = findViewById(R.id.product_desc);
        TextView priceView = findViewById(R.id.product_price);
        Spinner colorSpinner = findViewById(R.id.spinner_color);
        Spinner sizeSpinner = findViewById(R.id.spinner_size);
        Button addToCartBtn = findViewById(R.id.btn_add_to_cart);

        // Get data from intent
        String name = getIntent().getStringExtra(EXTRA_NAME);
        String desc = getIntent().getStringExtra(EXTRA_DESC);
        double price = getIntent().getDoubleExtra(EXTRA_PRICE, 0);
        int imageRes = getIntent().getIntExtra(EXTRA_IMAGE, 0);

        String[] colors = getIntent().getStringArrayExtra(EXTRA_COLORS);
        String[] sizes = getIntent().getStringArrayExtra(EXTRA_SIZES);

        // Default values if not provided
        if (colors == null || colors.length == 0) colors = new String[]{"Default"};
        if (sizes == null || sizes.length == 0) sizes = new String[]{"One Size"};

        // Set data
        nameView.setText(name);
        descView.setText(desc);
        priceView.setText("KSh " + String.format("%.2f", price));
        imageView.setImageResource(imageRes);

        // Setup color spinner
        ArrayAdapter<String> colorAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, colors);
        colorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colorSpinner.setAdapter(colorAdapter);

        // Setup size spinner
        ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, sizes);
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sizeSpinner.setAdapter(sizeAdapter);

        // Handle Add to Cart click
        addToCartBtn.setOnClickListener(v -> {
            String selectedColor = colorSpinner.getSelectedItem().toString();
            String selectedSize = sizeSpinner.getSelectedItem().toString();

            // Create CartItem with selected attributes
            CartItem item = new CartItem(
                    name + " (" + selectedColor + ", " + selectedSize + ")",
                    desc, price, 1, imageRes
            );

            CartManager.getInstance().addItem(item);
            Toast.makeText(ProductDetailsActivity.this,
                    name + " added to cart", Toast.LENGTH_SHORT).show();
        });
    }
}
