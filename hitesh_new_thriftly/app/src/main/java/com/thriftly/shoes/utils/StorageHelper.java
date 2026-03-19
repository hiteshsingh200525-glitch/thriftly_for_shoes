package com.thriftly.shoes.utils;

import android.net.Uri;
import com.google.android.gms.tasks.Task;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

/**
 * Helper class for uploading images to Firebase Storage.
 */
public class StorageHelper {
    private static StorageHelper instance;
    private final FirebaseStorage storage;

    private StorageHelper() {
        storage = FirebaseStorage.getInstance();
    }

    public static StorageHelper getInstance() {
        if (instance == null) instance = new StorageHelper();
        return instance;
    }

    /**
     * Upload an image to Firebase Storage under "products/{fileName}"
     * @param fileUri  Local URI of the image to upload
     * @param fileName Unique file name (e.g. UUID + ".jpg")
     * @return UploadTask that can be observed for progress and completion
     */
    public UploadTask uploadProductImage(Uri fileUri, String fileName) {
        StorageReference ref = storage.getReference()
                .child("products")
                .child(fileName);
        return ref.putFile(fileUri);
    }

    /**
     * Get the download URL after a successful upload
     * @param fileName The file name used during upload
     * @return Task yielding the download URL string
     */
    public Task<Uri> getDownloadUrl(String fileName) {
        return storage.getReference()
                .child("products")
                .child(fileName)
                .getDownloadUrl();
    }
}
