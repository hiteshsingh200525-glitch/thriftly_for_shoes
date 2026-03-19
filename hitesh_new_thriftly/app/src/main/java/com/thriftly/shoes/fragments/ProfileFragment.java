package com.thriftly.shoes.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.thriftly.shoes.AdminActivity;
import com.thriftly.shoes.LoginActivity;
import com.thriftly.shoes.R;
import com.thriftly.shoes.utils.FirebaseAuthHelper;
import com.thriftly.shoes.utils.FirestoreHelper;

/**
 * Profile fragment — displays user info and provides logout + admin access.
 */
public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail;
    private Button btnLogout, btnAdmin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvName   = view.findViewById(R.id.tvName);
        tvEmail  = view.findViewById(R.id.tvEmail);
        btnLogout= view.findViewById(R.id.btnLogout);
        btnAdmin = view.findViewById(R.id.btnAdmin);

        loadUserInfo();

        btnLogout.setOnClickListener(v -> {
            FirebaseAuthHelper.getInstance().logout();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finishAffinity();
        });

        btnAdmin.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AdminActivity.class)));

        return view;
    }

    private void loadUserInfo() {
        String userId = FirebaseAuthHelper.getInstance().getCurrentUserId();
        if (userId == null) return;

        FirestoreHelper.getInstance().getUser(userId)
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        tvName.setText(doc.getString("name"));
                        tvEmail.setText(doc.getString("email"));
                        // Show Admin button only for admins
                        Boolean isAdmin = doc.getBoolean("isAdmin");
                        btnAdmin.setVisibility(Boolean.TRUE.equals(isAdmin)
                                ? View.VISIBLE : View.GONE);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to load profile: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}
