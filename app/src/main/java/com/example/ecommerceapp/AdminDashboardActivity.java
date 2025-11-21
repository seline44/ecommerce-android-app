package com.example.ecommerceapp;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure you use the final layout file 'activity_admin_dashboard_final.xml'
        setContentView(R.layout.activity_admin_dashboard);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // --- 1. Load the OrderFragment by default ---
        if (savedInstanceState == null) {
            // Load the OrderFragment by default.
            loadFragment(new OrderFragment(), true);
            bottomNavigationView.setSelectedItemId(R.id.nav_manage_orders);
        }

        // --- 2. Set up the BottomNavigationView listener ---
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if (itemId == R.id.nav_manage_orders) {
                    selectedFragment = new OrderFragment();
                } else if (itemId == R.id.nav_manage_users) {
                    selectedFragment = new UsersFragment();
                } else if (itemId == R.id.nav_analytics) {
                    // Assuming Analytics will be a separate fragment later
                    // For now, we'll use OrderFragment as a placeholder
                    selectedFragment = new OrderFragment();
                }

                if (selectedFragment != null) {
                    loadFragment(selectedFragment, false);
                    return true;
                }
                return false;
            }
        });
    }


    /**
     * Replaces the fragment in the container.
     * @param fragment The fragment to load.
     * @param isInitial True if this is the first fragment load (uses .add), False for subsequent loads (uses .replace).
     */
    private void loadFragment(Fragment fragment, boolean isInitial) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

        // Use .replace for all operations
        fragmentTransaction.replace(R.id.fragment_container, fragment);

        // Optional: Add a smooth transition animation
        fragmentTransaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE);

        // Commit the transaction.
        fragmentTransaction.commit();
    }
}