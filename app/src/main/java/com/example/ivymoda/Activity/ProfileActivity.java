package com.example.ivymoda.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ivymoda.AppDatabase;
import com.example.ivymoda.Entity.TaiKhoan;
import com.example.ivymoda.LoginActivity;
import com.example.ivymoda.R;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvFullName, tvEmail, tvAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvUsername = findViewById(R.id.tvUsername);
        tvFullName = findViewById(R.id.tvFullName);
        tvEmail = findViewById(R.id.tvEmail);
        tvAddress = findViewById(R.id.tvAddress);
        Button btnLogout = findViewById(R.id.btnLogout);

        String username = getIntent().getStringExtra("USERNAME");

        if (username != null && !username.isEmpty()) {
            loadUserProfile(username);
        } else {
            Toast.makeText(this, "Không có thông tin người dùng", Toast.LENGTH_SHORT).show();
        }

        btnLogout.setOnClickListener(v -> {
            // Clear SharedPreferences
            SharedPreferences.Editor editor = getSharedPreferences(LoginActivity.MY_PREFS, MODE_PRIVATE).edit();
            editor.remove("LOGGED_IN_USER");
            editor.apply();

            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadUserProfile(String username) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            TaiKhoan user = db.taiKhoanDao().getByTenDangNhap(username);

            runOnUiThread(() -> {
                if (user != null) {
                    tvUsername.setText(user.getTenDangNhap());
                    tvFullName.setText(user.getHoTen());
                    tvEmail.setText(user.getEmail());
                    tvAddress.setText(user.getDiaChi() != null ? user.getDiaChi() : "Chưa cập nhật");
                } else {
                    Toast.makeText(this, "Không thể tải hồ sơ người dùng", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
