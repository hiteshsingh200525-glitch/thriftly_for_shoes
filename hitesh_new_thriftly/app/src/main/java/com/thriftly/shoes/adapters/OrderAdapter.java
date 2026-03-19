package com.thriftly.shoes.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.thriftly.shoes.R;
import com.thriftly.shoes.models.Order;
import java.util.List;

/**
 * RecyclerView adapter for orders.
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final Context context;
    private final List<Order> orders;

    public OrderAdapter(Context context, List<Order> orders) {
        this.context = context;
        this.orders  = orders;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvProductName.setText(order.getProductName());
        holder.tvPrice.setText("₹" + String.format("%.0f", order.getTotalPrice()));
        holder.tvStatus.setText("Status: " + order.getStatus());
        // Color-code status badge
        int color = order.getStatus().equals("Completed")
                ? context.getColor(R.color.status_completed)
                : context.getColor(R.color.status_placed);
        holder.tvStatus.setTextColor(color);
    }

    @Override
    public int getItemCount() { return orders.size(); }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvPrice, tvStatus;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice       = itemView.findViewById(R.id.tvPrice);
            tvStatus      = itemView.findViewById(R.id.tvStatus);
        }
    }
}
