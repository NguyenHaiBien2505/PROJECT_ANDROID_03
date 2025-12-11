package com.example.ivymoda.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ivymoda.Activity.CartActivity;
import com.example.ivymoda.Entity.SanPham;
import com.example.ivymoda.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private final List<CartActivity.CartItem> cartItems;
    private final CartActivity activity;

    public CartAdapter(List<CartActivity.CartItem> cartItems, CartActivity activity) {
        this.cartItems = cartItems;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartActivity.CartItem item = cartItems.get(position);
        SanPham sp = item.product;

        holder.tvProductName.setText(sp.tenSanPham);
        holder.tvSize.setText("Size: " + item.size);
        holder.tvQuantity.setText(String.valueOf(item.quantity));

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        holder.tvPrice.setText(fmt.format(sp.giaBan * item.quantity) + "đ");

        Context context = holder.itemView.getContext();
        int imageResId = 0;
        if (sp.hinhAnh != null && !sp.hinhAnh.isEmpty()) {
            imageResId = context.getResources().getIdentifier(sp.hinhAnh, "drawable", context.getPackageName());
        }

        if (imageResId != 0) {
            holder.imgProduct.setImageResource(imageResId);
        } else {
            holder.imgProduct.setImageResource(R.drawable.placeholder);
        }

        holder.btnIncrease.setOnClickListener(v -> {
            int newQuantity = item.quantity + 1;
            activity.updateItemQuantity(item.cartItemId, newQuantity);
        });

        holder.btnDecrease.setOnClickListener(v -> {
            if (item.quantity > 1) {
                int newQuantity = item.quantity - 1;
                activity.updateItemQuantity(item.cartItemId, newQuantity);
            } else {
                // If quantity is 1, decreasing removes the item
                activity.removeItemFromCart(item.cartItemId);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            activity.removeItemFromCart(item.cartItemId);
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvProductName, tvSize, tvQuantity, tvPrice;
        View btnIncrease, btnDecrease, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvSize = itemView.findViewById(R.id.tvSize);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
