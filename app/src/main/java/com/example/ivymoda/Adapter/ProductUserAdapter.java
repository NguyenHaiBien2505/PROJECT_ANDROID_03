package com.example.ivymoda.Adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ivymoda.Entity.SanPham;
import com.example.ivymoda.R;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductUserAdapter extends RecyclerView.Adapter<ProductUserAdapter.ProductViewHolder> {

    private List<SanPham> productList;
    private Context context;

    public ProductUserAdapter(Context context, List<SanPham> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_user, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        SanPham product = productList.get(position);
        if (product == null) {
            return;
        }

        // Load image using Glide
        String hinhAnh = product.getHinhAnh();
        if (hinhAnh != null && !hinhAnh.isEmpty()) {
            if (hinhAnh.startsWith("content://")) {
                Glide.with(context)
                        .load(Uri.parse(hinhAnh))
                        .placeholder(R.drawable.placeholder)
                        .into(holder.imgProduct);
            } else {
                int imageResId = context.getResources().getIdentifier(hinhAnh, "drawable", context.getPackageName());
                Glide.with(context)
                        .load(imageResId)
                        .placeholder(R.drawable.placeholder)
                        .into(holder.imgProduct);
            }
        } else {
            Glide.with(context)
                    .load(R.drawable.placeholder)
                    .into(holder.imgProduct);
        }

        // Set product name
        holder.tvProductName.setText(product.tenSanPham);

        // Format and set product price
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.tvProductPrice.setText(currencyFormat.format(product.giaBan));

        // TODO: Set OnClickListener for add to cart button if needed
        // holder.btnAddToCart.setOnClickListener(...);
    }

    @Override
    public int getItemCount() {
        if (productList != null) {
            return productList.size();
        }
        return 0;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgProduct;
        private final TextView tvProductName;
        private final TextView tvProductPrice;
        private final ImageView btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
