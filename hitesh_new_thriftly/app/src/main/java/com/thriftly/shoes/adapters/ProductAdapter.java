package com.thriftly.shoes.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.thriftly.shoes.R;
import com.thriftly.shoes.models.Product;
import java.util.List;

/**
 * RecyclerView adapter for product cards.
 * Supports both normal browsing mode and admin mode (shows delete icon).
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final Context context;
    private final List<Product> products;
    private final OnProductClickListener listener;
    private boolean adminMode = false;

    public ProductAdapter(Context context, List<Product> products, OnProductClickListener listener) {
        this.context  = context;
        this.products = products;
        this.listener = listener;
    }

    public void setAdminMode(boolean adminMode) {
        this.adminMode = adminMode;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.tvName.setText(product.getName());
        holder.tvBrand.setText(product.getBrand());
        holder.tvSize.setText("Size: " + product.getSize());
        holder.tvPrice.setText("₹" + String.format("%.0f", product.getPrice()));

        Glide.with(context)
                .load(product.getImageUrl())
                .placeholder(R.drawable.ic_shoe_placeholder)
                .centerCrop()
                .into(holder.ivProduct);

        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));

        // In admin mode, show a delete icon instead of normal click
        if (adminMode) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> listener.onProductClick(product));
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return products.size(); }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvBrand, tvSize, tvPrice;
        ImageButton btnDelete;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName    = itemView.findViewById(R.id.tvName);
            tvBrand   = itemView.findViewById(R.id.tvBrand);
            tvSize    = itemView.findViewById(R.id.tvSize);
            tvPrice   = itemView.findViewById(R.id.tvPrice);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
