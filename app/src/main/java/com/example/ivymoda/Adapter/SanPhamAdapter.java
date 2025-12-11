package com.example.ivymoda.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ivymoda.Activity.ProductDetailActivity;
import com.example.ivymoda.AppDatabase;
import com.example.ivymoda.DAO.GioHang_SanPhamDao;
import com.example.ivymoda.DAO.TaiKhoanDao;
import com.example.ivymoda.Entity.GioHang;
import com.example.ivymoda.Entity.GioHang_SanPham;
import com.example.ivymoda.Entity.SanPham;
import com.example.ivymoda.Entity.TaiKhoan;
import com.example.ivymoda.R;

import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SanPhamAdapter extends RecyclerView.Adapter<SanPhamAdapter.ViewHolder> {

    private final List<SanPham> list;
    private Context context;

    public SanPhamAdapter(List<SanPham> list) {
        this.list = list;
    }

    public SanPhamAdapter(List<SanPham> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        this.context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_sanpham, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        SanPham sp = list.get(position);
        h.tvTen.setText(sp.tenSanPham);
        h.tvGia.setText(formatPrice(sp.giaBan));

        // Hiển thị ảnh với Glide
        String hinhAnh = sp.getHinhAnh();
        if (hinhAnh != null && !hinhAnh.isEmpty()) {
            if (hinhAnh.startsWith("content://")) {
                Glide.with(context).load(Uri.parse(hinhAnh)).placeholder(R.drawable.placeholder).into(h.imgSanPham);
            } else {
                int imageResId = context.getResources().getIdentifier(hinhAnh, "drawable", context.getPackageName());
                Glide.with(context).load(imageResId).placeholder(R.drawable.placeholder).into(h.imgSanPham);
            }
        } else {
            Glide.with(context).load(R.drawable.placeholder).into(h.imgSanPham);
        }

        // Hiển thị tag New
        h.tvNewTag.setVisibility(sp.ngayTao.getTime() > System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000 ? View.VISIBLE : View.GONE);

        // Hiển thị màu sắc
        h.layoutColors.removeAllViews();
        if (sp.mauSac != null && !sp.mauSac.isEmpty()) {
            String[] colors = sp.mauSac.split(",");
            for (String color : colors) {
                color = color.trim().toLowerCase();
                View dot = createColorDot(h.itemView.getContext(), color);
                h.layoutColors.addView(dot);
            }
        }

        // Xử lý chọn size
        h.tvSelectSize.setOnClickListener(v -> showSizeSelector(v.getContext(), sp, position));

        // Xử lý click vào sản phẩm (chi tiết)
        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ProductDetailActivity.class);
            intent.putExtra("sanPham", sp);
            v.getContext().startActivity(intent);
        });

        // ============ QUAN TRỌNG: Xử lý nút thêm vào giỏ hàng ============ 
        h.ivCart.setOnClickListener(v -> {
            // Hiển thị dialog chọn size trước khi thêm vào giỏ hàng
            showSizeSelectorForAddToCart(context, sp);
        });

        // Xử lý nút yêu thích (tạm thời chỉ đổi icon)
        h.ivFavorite.setOnClickListener(v -> {
            if (h.ivFavorite.getTag() != null && h.ivFavorite.getTag().equals("filled")) {
                h.ivFavorite.setImageResource(R.drawable.ic_favorite_border);
                h.ivFavorite.setTag("border");
                Toast.makeText(context, "Đã bỏ yêu thích", Toast.LENGTH_SHORT).show();
            } else {
//                h.ivFavorite.setImageResource(R.drawable.ic_favorite_filled);
                h.ivFavorite.setTag("filled");
                Toast.makeText(context, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override public int getItemCount() { return list.size(); }

    private String formatPrice(double price) {
        NumberFormat f = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        return f.format(price).replace("₫", " đ");
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgSanPham, ivFavorite, ivCart;
        TextView tvTen, tvGia, tvNewTag, tvSelectSize;
        LinearLayout layoutColors;

        ViewHolder(@NonNull View v) {
            super(v);
            imgSanPham = v.findViewById(R.id.imgSanPham);
            tvTen = v.findViewById(R.id.tvTenSP);
            tvGia = v.findViewById(R.id.tvGia);
            tvNewTag = v.findViewById(R.id.tvNewTag);
            layoutColors = v.findViewById(R.id.layoutColors);
            ivFavorite = v.findViewById(R.id.ivFavorite);
            ivCart = v.findViewById(R.id.ivCart);
            tvSelectSize = v.findViewById(R.id.tvSelectSize);

            // Khởi tạo tag cho nút yêu thích
            ivFavorite.setTag("border");
        }
    }

    // Dialog chọn size để thêm vào giỏ hàng
    private void showSizeSelectorForAddToCart(Context context, SanPham sp) {
        if (sp.size == null || sp.size.trim().isEmpty()) {
            Toast.makeText(context, "Sản phẩm không có size", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] sizes = sp.size.split(",");
        for (int i = 0; i < sizes.length; i++) {
            sizes[i] = sizes[i].trim();
        }

        new AlertDialog.Builder(context)
                .setTitle("Chọn size cho " + sp.tenSanPham)
                .setItems(sizes, (dialog, which) -> {
                    // Thêm vào giỏ hàng với size đã chọn
                    addToCart(sp, sizes[which]);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Thêm sản phẩm vào giỏ hàng
    private void addToCart(SanPham sanPham, String selectedSize) {
        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.getDatabase(context);

                // Lấy user mặc định (testuser)
                TaiKhoanDao taiKhoanDao = db.taiKhoanDao();
                TaiKhoan user = taiKhoanDao.getByTenDangNhap("testuser");

                if (user == null) {
                    // Tạo user test nếu chưa có
                    user = new TaiKhoan();
                    user.tenDangNhap = "testuser";
                    user.matKhau = "123456";
                    user.hoTen = "Người Dùng Test";
                    user.email = "test@ivymoda.com";
                    user.soDienThoai = "0909999999";
                    user.maVaiTro = 2; // User role
                    user.ngayTao = new Date();
                    taiKhoanDao.insert(user);
                    user = taiKhoanDao.getByTenDangNhap("testuser");
                }

                // Lấy giỏ hàng của user
                GioHang gioHang = db.gioHangDao().getByTaiKhoan(user.maTaiKhoan);

                // Nếu chưa có giỏ hàng, tạo mới
                if (gioHang == null) {
                    gioHang = new GioHang();
                    gioHang.maTaiKhoan = user.maTaiKhoan;
                    gioHang.ngayTao = new Date();
                    db.gioHangDao().insert(gioHang);
                    gioHang = db.gioHangDao().getByTaiKhoan(user.maTaiKhoan);
                }

                // Kiểm tra sản phẩm đã có trong giỏ chưa
                GioHang_SanPhamDao gioHangSPDao = db.gioHangSPDao();
                GioHang_SanPham existingItem = gioHangSPDao.getByGioHangAndSanPham(
                        gioHang.maGioHang, sanPham.maSanPham);

                if (existingItem != null) {
                    // Tăng số lượng nếu đã có
                    existingItem.soLuong++;
                    gioHangSPDao.update(existingItem);
                    ((android.app.Activity) context).runOnUiThread(() ->
                            Toast.makeText(context, "Đã tăng số lượng sản phẩm trong giỏ hàng", Toast.LENGTH_SHORT).show());
                } else {
                    // Thêm mới vào giỏ hàng
                    GioHang_SanPham newItem = new GioHang_SanPham();
                    newItem.maGioHang = gioHang.maGioHang;
                    newItem.maSanPham = sanPham.maSanPham;
                    newItem.soLuong = 1;
                    // Có thể lưu size nếu entity có field size
                    gioHangSPDao.insert(newItem);
                    ((android.app.Activity) context).runOnUiThread(() ->
                            Toast.makeText(context, "Đã thêm " + sanPham.tenSanPham + " (Size: " + selectedSize + ") vào giỏ hàng", Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                e.printStackTrace();
                ((android.app.Activity) context).runOnUiThread(() ->
                        Toast.makeText(context, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    // Dialog chọn size (cho chức năng cũ)
    private void showSizeSelector(Context context, SanPham sp, int position) {
        if (sp.size == null || sp.size.trim().isEmpty()) {
            Toast.makeText(context, "Không có size", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] sizes = sp.size.split(",");
        for (int i = 0; i < sizes.length; i++) {
            sizes[i] = sizes[i].trim();
            if (sizes[i].isEmpty()) continue;
        }

        new AlertDialog.Builder(context)
                .setTitle("Chọn size cho " + sp.tenSanPham)
                .setItems(sizes, (dialog, which) -> {
                    Toast.makeText(context, "Đã chọn size: " + sizes[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private View createColorDot(Context ctx, String colorName) {
        View dot = new View(ctx);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(28, 28);
        params.setMargins(0, 0, 8, 0);
        dot.setLayoutParams(params);
        dot.setBackgroundResource(R.drawable.bg_color_circle);

        int color = Color.GRAY;
        switch (colorName.toLowerCase()) {
            case "trắng":
                dot.setBackgroundResource(R.drawable.bg_color_white);
                break;
            case "đen":
                dot.setBackgroundResource(R.drawable.bg_color_black);
                break;
            case "xanh":
                dot.setBackgroundResource(R.drawable.bg_color_green);
                break;
            case "hồng":
                dot.setBackgroundResource(R.drawable.bg_color_pink);
                break;
            case "vàng":
                dot.setBackgroundResource(R.drawable.bg_color_yellow);
                break;
            case "xám":
                dot.setBackgroundResource(R.drawable.bg_color_gray);
                break;
            case "đỏ":
                dot.setBackgroundResource(R.drawable.bg_color_red);
                break;
            case "tím":
                dot.setBackgroundResource(R.drawable.bg_color_purple);
                break;
            case "nâu":
                dot.setBackgroundResource(R.drawable.bg_color_brown);
                break;
            case "cam":
                dot.setBackgroundResource(R.drawable.bg_color_orange);
                break;
            default:
                dot.setBackgroundResource(R.drawable.bg_color_gray);
                break;
        }
        return dot;
    }



}
