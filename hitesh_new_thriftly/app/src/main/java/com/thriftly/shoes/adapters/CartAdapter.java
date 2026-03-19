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
import com.thriftly.shoes.models.CartItem;
import java.util.List;

/**
 * RecyclerView adapter for cart items with remove button.
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartItemRemoveListener {
        void onRemoveItem(CartItem item, int position);
    }

    private final Context context;
    private final List<CartItem> items;
    private final OnCartItemRemoveListener listener;

    public CartAdapter(Context context, List<CartItem> items, OnCartItemRemoveListener listener) {
        this.context  = context;
        this.items    = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.tvName.setText(item.getName());
        holder.tvBrand.setText(item.getBrand());
        holder.tvSize.setText("Size: " + item.getSize());
        holder.tvPrice.setText("₹" + String.format("%.0f", item.getPrice()));
        Glide.with(context)
                .load(item.getImageUrl())
                .placeholder(R.drawable.ic_shoe_placeholder)
                .centerCrop()
                .into(holder.ivProduct);
        holder.btnRemove.setOnClickListener(v -> listener.onRemoveItem(item, holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvBrand, tvSize, tvPrice;
        ImageButton btnRemove;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName    = itemView.findViewById(R.id.tvName);
            tvBrand   = itemView.findViewById(R.id.tvBrand);
            tvSize    = itemView.findViewById(R.id.tvSize);
            tvPrice   = itemView.findViewById(R.id.tvPrice);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
