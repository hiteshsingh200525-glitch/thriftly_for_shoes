package com.thriftly.shoes.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentReference;
import com.thriftly.shoes.R;
import com.thriftly.shoes.models.Product;
import com.thriftly.shoes.utils.FirebaseAuthHelper;
import com.thriftly.shoes.utils.FirestoreHelper;
import com.thriftly.shoes.utils.StorageHelper;
import java.util.UUID;

/**
 * Sell fragment — lets the user upload a photo and fill in shoe details.
 */
public class SellFragment extends Fragment {

    private static final int PICK_IMAGE_REQUEST = 101;

    private ImageView ivPreview;
    private EditText etName, etBrand, etSize, etPrice, etDescription;
    private Spinner spinnerCondition;
    private Button btnPickImage, btnUpload;
    private ProgressBar progressBar;

    private Uri selectedImageUri = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sell, container, false);

        ivPreview       = view.findViewById(R.id.ivPreview);
        etName          = view.findViewById(R.id.etName);
        etBrand         = view.findViewById(R.id.etBrand);
        etSize          = view.findViewById(R.id.etSize);
        etPrice         = view.findViewById(R.id.etPrice);
        etDescription   = view.findViewById(R.id.etDescription);
        spinnerCondition= view.findViewById(R.id.spinnerCondition);
        btnPickImage    = view.findViewById(R.id.btnPickImage);
        btnUpload       = view.findViewById(R.id.btnUpload);
        progressBar     = view.findViewById(R.id.progressBar);

        // Populate condition spinner
        ArrayAdapter<String> condAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"New", "Like New", "Good", "Fair"});
        condAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCondition.setAdapter(condAdapter);

        btnPickImage.setOnClickListener(v -> openImagePicker());
        btnUpload.setOnClickListener(v -> validateAndUpload());

        return view;
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Shoe Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK
                && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            Glide.with(this).load(selectedImageUri).into(ivPreview);
        }
    }

    private void validateAndUpload() {
        String name        = etName.getText().toString().trim();
        String brand       = etBrand.getText().toString().trim();
        String sizeStr     = etSize.getText().toString().trim();
        String priceStr    = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String condition   = spinnerCondition.getSelectedItem().toString();

        if (selectedImageUri == null) {
            Toast.makeText(getContext(), "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(brand)
                || TextUtils.isEmpty(sizeStr) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(getContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try { price = Double.parseDouble(priceStr); }
        catch (NumberFormatException e) {
            etPrice.setError("Invalid price"); return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnUpload.setEnabled(false);

        // Upload image → get URL → save product
        String fileName = UUID.randomUUID().toString() + ".jpg";
        StorageHelper.getInstance().uploadProductImage(selectedImageUri, fileName)
                .addOnSuccessListener(taskSnapshot ->
                        StorageHelper.getInstance().getDownloadUrl(fileName)
                                .addOnSuccessListener(uri -> {
                                    String userId    = FirebaseAuthHelper.getInstance().getCurrentUserId();
                                    String imageUrl  = uri.toString();
                                    // Seller name fetched from Firestore user doc
                                    FirestoreHelper.getInstance().getUser(userId)
                                            .addOnSuccessListener(doc -> {
                                                String sellerName = doc.getString("name");
                                                Product product = new Product(
                                                        name, brand, sizeStr, price, condition,
                                                        imageUrl, userId, sellerName, description);
                                                saveProduct(product);
                                            });
                                })
                )
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnUpload.setEnabled(true);
                    Toast.makeText(getContext(), "Upload failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void saveProduct(Product product) {
        FirestoreHelper.getInstance().addProduct(product)
                .addOnSuccessListener((DocumentReference ref) -> {
                    progressBar.setVisibility(View.GONE);
                    btnUpload.setEnabled(true);
                    Toast.makeText(getContext(), "Shoe listed successfully! 🎉",
                            Toast.LENGTH_SHORT).show();
                    clearForm();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnUpload.setEnabled(true);
                    Toast.makeText(getContext(), "Save failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void clearForm() {
        etName.setText("");
        etBrand.setText("");
        etSize.setText("");
        etPrice.setText("");
        etDescription.setText("");
        ivPreview.setImageResource(R.drawable.ic_camera_placeholder);
        selectedImageUri = null;
    }
}
