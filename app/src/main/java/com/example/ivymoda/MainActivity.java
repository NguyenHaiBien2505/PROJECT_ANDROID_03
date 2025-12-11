package com.example.ivymoda;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ivymoda.Activity.CartActivity;
import com.example.ivymoda.Activity.ProfileActivity;
import com.example.ivymoda.Adapter.SanPhamAdapter;
import com.example.ivymoda.DAO.DanhMucDao;
import com.example.ivymoda.DAO.SanPhamDao;
import com.example.ivymoda.DAO.TaiKhoanDao;
import com.example.ivymoda.DAO.VaiTroDao;
import com.example.ivymoda.Entity.DanhMuc;
import com.example.ivymoda.Entity.SanPham;
import com.example.ivymoda.Entity.TaiKhoan;
import com.example.ivymoda.Entity.VaiTro;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SanPhamAdapter adapter;
    private List<SanPham> sanPhamList = new ArrayList<>();
    private List<SanPham> originalList = new ArrayList<>();
    private AppDatabase db;
    private String loggedInUsername;
    private String currentSort = "none";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_long);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.MY_PREFS, MODE_PRIVATE);
        loggedInUsername = prefs.getString("LOGGED_IN_USER", null);

        if (loggedInUsername == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = AppDatabase.getDatabase(this);

        recyclerView = findViewById(R.id.recyclerView);
        adapter = new SanPhamAdapter(sanPhamList, this);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(adapter);

        setupBottomNavigation();

        TextView tvFilter = findViewById(R.id.tvFilter);
        tvFilter.setOnClickListener(v -> showFilterDialog());

        TextView tvSort = findViewById(R.id.tvSort);
        tvSort.setOnClickListener(v -> showSortDialog());

        loadSanPham(); // Load products after setup
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true; // Already here
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(MainActivity.this, CartActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("USERNAME", loggedInUsername);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    private void loadSanPham() {
        new Thread(() -> {
            List<SanPham> list = db.sanPhamDao().getAll();
            originalList.clear();
            originalList.addAll(list);
            sanPhamList.clear();
            sanPhamList.addAll(list);
            runOnUiThread(() -> adapter.notifyDataSetChanged());
        }).start();
    }

    private void showFilterDialog() {
        // A placeholder for your filter dialog logic
        Toast.makeText(this, "Filter dialog is not implemented yet.", Toast.LENGTH_SHORT).show();
    }

    private void showSortDialog() {
        final String[] sortOptions = {"Mặc định", "Giá: Thấp đến cao", "Giá: Cao đến thấp"};
        int checkedItem = 0;
        if (currentSort.equals("low_to_high")) checkedItem = 1;
        if (currentSort.equals("high_to_low")) checkedItem = 2;

        new AlertDialog.Builder(this)
                .setTitle("Sắp xếp sản phẩm")
                .setSingleChoiceItems(sortOptions, checkedItem, (dialog, which) -> {
                    switch (which) {
                        case 0: currentSort = "none"; break;
                        case 1: currentSort = "low_to_high"; break;
                        case 2: currentSort = "high_to_low"; break;
                    }
                    applySort();
                    dialog.dismiss();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void applySort() {
        if (currentSort.equals("none")) {
            sanPhamList.clear();
            sanPhamList.addAll(originalList);
        } else {
            if (currentSort.equals("low_to_high")) {
                Collections.sort(sanPhamList, (o1, o2) -> Double.compare(o1.giaBan, o2.giaBan));
            } else if (currentSort.equals("high_to_low")) {
                Collections.sort(sanPhamList, (o1, o2) -> Double.compare(o2.giaBan, o1.giaBan));
            }
        }
        adapter.notifyDataSetChanged();
    }
}
