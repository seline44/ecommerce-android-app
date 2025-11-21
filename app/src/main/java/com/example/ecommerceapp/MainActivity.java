package com.example.ecommerceapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // This layout is the simple shell with the FragmentContainerView and BottomNavigationView
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Load the ShopFragment by default when the app starts
        if (savedInstanceState == null) {
            replaceFragment(new ShopFragment());
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }

        // Set up the listener for the navigation bar
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                replaceFragment(new ShopFragment()); // Your product list fragment
                return true;
            } else if (itemId == R.id.nav_cart) {
                replaceFragment(new CartFragment()); // A new fragment to show the cart
                return true;
            } else if (itemId == R.id.nav_orders) {
                replaceFragment(new OrderHistoryFragment()); // A new fragment for order history
                return true;
            }
            return false;
        });
    }

    // Helper method to switch between fragments
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.commit();
    }
}
