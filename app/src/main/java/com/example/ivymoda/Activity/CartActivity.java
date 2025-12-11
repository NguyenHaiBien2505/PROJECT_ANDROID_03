package com.example.ivymoda.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ivymoda.Adapter.CartAdapter;
import com.example.ivymoda.AppDatabase;
import com.example.ivymoda.DAO.GioHang_SanPhamDao;
import com.example.ivymoda.DAO.SanPhamDao;
import com.example.ivymoda.DAO.TaiKhoanDao;
import com.example.ivymoda.Entity.GioHang;
import com.example.ivymoda.Entity.GioHang_SanPham;
import com.example.ivymoda.Entity.SanPham;
import com.example.ivymoda.Entity.TaiKhoan;
import com.example.ivymoda.R;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private TextView tvTotalPrice, tvEmptyCart;
    private Button btnCheckout;

    private String loggedInUsername = "testuser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        initViews();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewCart);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        btnCheckout = findViewById(R.id.btnCheckout);

        adapter = new CartAdapter(cartItems, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    private void loadCartItems() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            TaiKhoanDao taiKhoanDao = db.taiKhoanDao();
            SanPhamDao sanPhamDao = db.sanPhamDao();
            GioHang_SanPhamDao gioHangSPDao = db.gioHangSPDao();

            TaiKhoan user = taiKhoanDao.getByTenDangNhap(loggedInUsername);
            if (user == null) {
                runOnUiThread(() -> {
                    Toast.makeText(CartActivity.this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
                    cartItems.clear();
                    updateCartView();
                });
                return;
            }

            GioHang gioHang = db.gioHangDao().getByTaiKhoan(user.maTaiKhoan);
            if (gioHang == null) {
                runOnUiThread(() -> {
                    cartItems.clear();
                    updateCartView();
                });
                return;
            }

            List<GioHang_SanPham> gioHangSanPhams = gioHangSPDao.getByGioHang(gioHang.maGioHang);
            List<CartItem> newCartItems = new ArrayList<>();

            for (GioHang_SanPham ghsp : gioHangSanPhams) {
                SanPham product = sanPhamDao.getSanPhamByIdSync(ghsp.maSanPham);
                if (product != null) {
                    CartItem cartItem = new CartItem();
                    cartItem.product = product;
                    cartItem.quantity = ghsp.soLuong;
                    cartItem.size = product.getSize(); // Assuming size is part of SanPham
                    cartItem.cartItemId = ghsp.id;
                    newCartItems.add(cartItem);
                }
            }

            runOnUiThread(() -> {
                cartItems.clear();
                cartItems.addAll(newCartItems);
                updateCartView();
            });
        }).start();
    }

    private void updateCartView() {
        if (cartItems.isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter.notifyDataSetChanged();
        }
        updateTotalPrice();
    }

    private void updateTotalPrice() {
        double total = calculateTotal();
        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        tvTotalPrice.setText("Tổng tiền: " + fmt.format(total) + "đ");
    }

    private double calculateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.product.giaBan * item.quantity;
        }
        return total;
    }

    public void removeItemFromCart(int cartItemId) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            db.gioHangSPDao().deleteById(cartItemId);
            loadCartItems(); // Reload the cart
        }).start();
    }

    public void updateItemQuantity(int cartItemId, int newQuantity) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            if (newQuantity > 0) {
                db.gioHangSPDao().updateQuantity(cartItemId, newQuantity);
            } else {
                db.gioHangSPDao().deleteById(cartItemId);
            }
            loadCartItems(); // Reload the cart
        }).start();
    }

    public static class CartItem implements Serializable {
        public SanPham product;
        public int quantity;
        public String size;
        public int cartItemId;
    }
}