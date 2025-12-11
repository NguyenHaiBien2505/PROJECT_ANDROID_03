package com.example.ivymoda.Activity;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ivymoda.AppDatabase;
import com.example.ivymoda.DAO.GioHangDao;
import com.example.ivymoda.DAO.GioHang_SanPhamDao;
import com.example.ivymoda.DAO.TaiKhoanDao;
import com.example.ivymoda.Entity.GioHang;
import com.example.ivymoda.Entity.GioHang_SanPham;
import com.example.ivymoda.Entity.SanPham;
import com.example.ivymoda.Entity.TaiKhoan;
import com.example.ivymoda.R;

import java.text.NumberFormat;
import java.util.Date;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private SanPham sanPham;
    private String selectedColor = "";
    private String selectedSize = "";
    private int quantity = 1;
    private String loggedInUsername = "testuser"; // Hardcoded for now

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        sanPham = (SanPham) getIntent().getSerializableExtra("PRODUCT");
        if (sanPham == null) {
            sanPham = (SanPham) getIntent().getSerializableExtra("sanPham");
        }

        if (sanPham == null) {
            Toast.makeText(this, "Không tải được sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadData();
    }

    private void loadData() {
        ImageView img = findViewById(R.id.imgProductDetail);
        TextView tvTen = findViewById(R.id.tvTenSPDetail);
        TextView tvGia = findViewById(R.id.tvGiaDetail);

        int imageResId = 0;
        if (sanPham.getHinhAnh() != null && !sanPham.getHinhAnh().isEmpty()) {
            imageResId = getResources().getIdentifier(sanPham.getHinhAnh(), "drawable", getPackageName());
        }

        if (imageResId != 0) {
            img.setImageResource(imageResId);
        } else {
            img.setImageResource(R.drawable.placeholder);
        }

        tvTen.setText(sanPham.tenSanPham.toUpperCase(Locale.getDefault()));
        tvGia.setText(formatPrice(sanPham.giaBan));

        loadOptions();
        setupQuantityButtons();
        setupMuaNgayButton();
        setupFavoriteButton();
    }

    private void loadOptions() {
        // Simplified load options
        loadColors();
        loadSizes();
    }

    private void loadColors() {
        LinearLayout layoutColors = findViewById(R.id.layoutColors);
        layoutColors.removeAllViews();
        String[] colors = sanPham.mauSac != null ? sanPham.mauSac.split(",\\s*") : new String[]{"Default"};
        for (String colorName : colors) {
            layoutColors.addView(createOptionButton(colorName, true));
        }
    }

    private void loadSizes() {
        LinearLayout layoutSizes = findViewById(R.id.layoutSizes);
        layoutSizes.removeAllViews();
        String[] sizes = sanPham.size != null ? sanPham.size.split(",\\s*") : new String[]{"S", "M", "L"};
        for (String size : sizes) {
            layoutSizes.addView(createOptionButton(size, false));
        }
    }

    private View createOptionButton(String text, boolean isColor) {
        TextView btn = new TextView(this);
        btn.setText(text);
        btn.setTextColor(Color.BLACK);
        btn.setTextSize(16);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(40, 24, 40, 24);
        btn.setBackgroundResource(R.drawable.bg_size_unselected);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, 140);
        params.setMarginEnd(20);
        btn.setLayoutParams(params);

        btn.setOnClickListener(v -> {
            if (isColor) {
                selectedColor = text;
            } else {
                selectedSize = text;
            }

            LinearLayout parent = (LinearLayout) v.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                parent.getChildAt(i).setBackgroundResource(R.drawable.bg_size_unselected);
                ((TextView) parent.getChildAt(i)).setTextColor(Color.BLACK);
            }
            v.setBackgroundResource(R.drawable.bg_size_selected);
            ((TextView) v).setTextColor(Color.WHITE);
        });

        return btn;
    }

    private void setupQuantityButtons() {
        TextView tvQty = findViewById(R.id.tvQuantity);
        findViewById(R.id.btnMinus).setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQty.setText(String.valueOf(quantity));
            }
        });
        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            quantity++;
            tvQty.setText(String.valueOf(quantity));
        });
    }

    private void setupMuaNgayButton() {
        findViewById(R.id.btnMuaNgay).setOnClickListener(v -> {
            if (selectedSize.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn kích thước", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedColor.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn màu", Toast.LENGTH_SHORT).show();
                return;
            }
            
            addToCart();
        });
    }

    private void addToCart() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            TaiKhoanDao taiKhoanDao = db.taiKhoanDao();
            GioHangDao gioHangDao = db.gioHangDao();
            GioHang_SanPhamDao gioHangSPDao = db.gioHangSPDao();

            // 1. Get User
            TaiKhoan user = taiKhoanDao.getByTenDangNhap(loggedInUsername);
            if (user == null) {
                runOnUiThread(() -> Toast.makeText(this, "Lỗi: Không tìm thấy người dùng.", Toast.LENGTH_SHORT).show());
                return;
            }

            // 2. Get or Create Cart
            GioHang gioHang = gioHangDao.getByTaiKhoan(user.maTaiKhoan);
            if (gioHang == null) {
                gioHang = new GioHang();
                gioHang.maTaiKhoan = user.maTaiKhoan;
                gioHang.ngayTao = new Date();
                long cartId = gioHangDao.insert(gioHang);
                gioHang.maGioHang = (int) cartId;
            }

            // 3. Check if product is already in cart
            GioHang_SanPham existingItem = gioHangSPDao.getByGioHangAndSanPham(gioHang.maGioHang, sanPham.maSanPham);

            if (existingItem != null) {
                // Update quantity
                existingItem.soLuong += quantity;
                gioHangSPDao.update(existingItem);
            } else {
                // Add new item
                GioHang_SanPham newItem = new GioHang_SanPham();
                newItem.maGioHang = gioHang.maGioHang;
                newItem.maSanPham = sanPham.maSanPham;
                newItem.soLuong = quantity;
                gioHangSPDao.insert(newItem);
            }

            runOnUiThread(() -> Toast.makeText(this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_LONG).show());

        }).start();
    }

    private void setupFavoriteButton() {
        ImageView ivFav = findViewById(R.id.ivFavorite);
        ivFav.setOnClickListener(v -> {
            // Favorite logic here
        });
    }

    private String formatPrice(double price) {
        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        return fmt.format(price) + "đ";
    }
}
