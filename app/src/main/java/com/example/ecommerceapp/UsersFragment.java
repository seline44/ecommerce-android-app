package com.example.ecommerceapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class UsersFragment extends Fragment {

    private RecyclerView usersRecyclerView;
    private UserAdapter userAdapter;
    private List<User> userList;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment (must contain a RecyclerView with the ID 'usersRecyclerView')
        View view = inflater.inflate(R.layout.fragment_users, container, false);

        // --- Initialization ---
        usersRecyclerView = view.findViewById(R.id.usersRecyclerView);
        db = FirebaseFirestore.getInstance();
        userList = new ArrayList<>();

        // --- THIS IS THE FIX ---
        // Create the adapter, passing BOTH the context (getContext()) and the empty list.
        userAdapter = new UserAdapter(getContext(), userList);

        // --- Setup RecyclerView ---
        usersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        usersRecyclerView.setAdapter(userAdapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // It's good practice to fetch data after the view has been created.
        fetchUsers();
    }

    private void fetchUsers() {
        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Clear the list before adding new data to prevent duplicates
                        userList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Convert each document from Firestore into a User object
                            User user = document.toObject(User.class);
                            userList.add(user);
                        }
                        // Notify the adapter that the data has changed, so it can update the UI
                        userAdapter.notifyDataSetChanged();
                    } else {
                        // Optional: Log the error or show a message to the user
                        // Log.w("UsersFragment", "Error getting documents.", task.getException());
                    }
                });
    }
}
