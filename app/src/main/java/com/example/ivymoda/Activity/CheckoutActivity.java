package com.example.ivymoda.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ivymoda.AppDatabase;
import com.example.ivymoda.DAO.GioHangDao;
import com.example.ivymoda.DAO.GioHang_SanPhamDao;
import com.example.ivymoda.DAO.SanPhamDao;
import com.example.ivymoda.DAO.TaiKhoanDao;
import com.example.ivymoda.Entity.GioHang;
import com.example.ivymoda.Entity.GioHang_SanPham;
import com.example.ivymoda.Entity.HoaDon;
import com.example.ivymoda.Entity.SanPham;
import com.example.ivymoda.Entity.SanPham_HoaDon;
import com.example.ivymoda.Entity.TaiKhoan;
import com.example.ivymoda.PayOSApi;
import com.example.ivymoda.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CheckoutActivity extends AppCompatActivity {

    private int maTaiKhoan = -1;
    private int maGioHang = -1;
    private String loggedInUsername = "testuser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        loadGioHangAndShow();
    }

    private void loadGioHangAndShow() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            TaiKhoanDao taiKhoanDao = db.taiKhoanDao();
            GioHangDao gioHangDao = db.gioHangDao();
            GioHang_SanPhamDao gioHangSPDao = db.gioHangSPDao();
            SanPhamDao sanPhamDao = db.sanPhamDao();

            TaiKhoan user = taiKhoanDao.getByTenDangNhap(loggedInUsername);
            if (user == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Không tìm thấy người dùng!", Toast.LENGTH_LONG).show();
                    finish();
                });
                return;
            }
            maTaiKhoan = user.maTaiKhoan;

            GioHang gioHang = gioHangDao.getByTaiKhoan(maTaiKhoan);
            if (gioHang == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Không tìm thấy giỏ hàng!", Toast.LENGTH_LONG).show();
                    finish();
                });
                return;
            }
            maGioHang = gioHang.maGioHang;

            List<GioHang_SanPham> listSP = gioHangSPDao.getByGioHang(maGioHang);
            if (listSP.isEmpty()) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Giỏ hàng của bạn đang trống", Toast.LENGTH_LONG).show();
                    finish();
                });
                return;
            }

            List<SanPham> productDetails = new ArrayList<>();
            for(GioHang_SanPham item : listSP) {
                SanPham product = sanPhamDao.getSanPhamByIdSync(item.maSanPham);
                if (product != null) {
                    productDetails.add(product);
                }
            }

            double tongTien = 0;
            StringBuilder chiTiet = new StringBuilder("Đơn hàng gồm:\n");
            for (GioHang_SanPham item : listSP) {
                SanPham sp = findProductById(productDetails, item.maSanPham);
                if (sp != null) {
                    double thanhTien = sp.giaBan * item.soLuong;
                    tongTien += thanhTien;
                    chiTiet.append("• ").append(sp.tenSanPham)
                            .append(" x").append(item.soLuong)
                            .append(" = ").append(formatPrice(thanhTien)).append("\n");
                }
            }

            double finalTongTien = tongTien;
            runOnUiThread(() -> {
                TextView tvChiTiet = findViewById(R.id.tvChiTietDonHang);
                TextView tvTongTien = findViewById(R.id.tvTongTien);
                Button btnThanhToan = findViewById(R.id.btnThanhToanPayOS);

                if (tvChiTiet != null) tvChiTiet.setText(chiTiet.toString());
                if (tvTongTien != null) tvTongTien.setText(formatPrice(finalTongTien));

                if (btnThanhToan != null) {
                    btnThanhToan.setOnClickListener(v -> createPayOSPayment(finalTongTien, listSP, productDetails));
                }
            });
        }).start();
    }

    private SanPham findProductById(List<SanPham> products, int id) {
        for (SanPham p : products) {
            if (p.maSanPham == id) {
                return p;
            }
        }
        return null;
    }

    private void createPayOSPayment(double tongTien, List<GioHang_SanPham> listSP, List<SanPham> productDetails) {
        int orderCode = 100000 + new Random().nextInt(900000);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("orderCode", orderCode);
        body.put("amount", (int) tongTien);
        body.put("description", "DH" + orderCode);
        body.put("returnUrl", "ivymoda://payment?status=success&orderCode=" + orderCode);
        body.put("cancelUrl", "ivymoda://payment?status=cancel&orderCode=" + orderCode);

        List<Map<String, Object>> items = new ArrayList<>();
        for (GioHang_SanPham item : listSP) {
            SanPham sp = findProductById(productDetails, item.maSanPham);
            if (sp != null) {
                Map<String, Object> i = new LinkedHashMap<>();
                i.put("name", sp.tenSanPham);
                i.put("quantity", item.soLuong);
                i.put("price", (int) sp.giaBan);
                items.add(i);
            }
        }
        body.put("items", items);

        String clientId = "d2205659-ce5c-4775-9c3b-2b45306ce0a6";
        String apiKey = "3cc76ca0-480c-454d-8ef6-830c081f9c5d";
        String checksumKey = "9e7bbebffd69c7178826e10c3420dbd0b863a42bdaf825065b3f281d9a25b0cb";

        @SuppressLint("DefaultLocale") String dataToSign = String.format("amount=%d&cancelUrl=%s&description=%s&orderCode=%d&returnUrl=%s",
                (int) tongTien,
                "ivymoda://payment?status=cancel&orderCode=" + orderCode,
                "DH" + orderCode,
                orderCode,
                "ivymoda://payment?status=success&orderCode=" + orderCode
        );

        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(checksumKey.getBytes("UTF-8"), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] hash = sha256_HMAC.doFinal(dataToSign.getBytes("UTF-8"));

            StringBuilder signature = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) signature.append('0');
                signature.append(hex);
            }
            body.put("signature", signature.toString());

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("https://api-merchant.payos.vn/v2/payment-requests/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            PayOSApi api = retrofit.create(PayOSApi.class);
            Call<Map<String, Object>> call = api.createPaymentRaw(clientId, apiKey, body);

            call.enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> res = response.body();
                        String code = (String) res.get("code");
                        if ("00".equals(code)) {
                            Map<String, Object> data = (Map<String, Object>) res.get("data");
                            String url = (String) data.get("checkoutUrl");

                            luuDonHangVaoDatabase(orderCode, tongTien, listSP, productDetails);
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                            Toast.makeText(CheckoutActivity.this, "Đang chuyển sang PayOS...", Toast.LENGTH_LONG).show();
                        } else {
                            String desc = (String) res.get("desc");
                            Toast.makeText(CheckoutActivity.this, "PayOS lỗi: " + desc, Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(CheckoutActivity.this, "Lỗi server PayOS", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Toast.makeText(CheckoutActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi tạo chữ ký: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void luuDonHangVaoDatabase(int orderCode, double tongTien, List<GioHang_SanPham> listSP, List<SanPham> productDetails) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);

            try {
                db.beginTransaction();

                HoaDon hoaDon = new HoaDon();
                hoaDon.orderCode = orderCode;
                hoaDon.maTaiKhoan = maTaiKhoan;
                hoaDon.tongTien = tongTien;
                hoaDon.trangThai = "Chờ thanh toán";
                hoaDon.ngayTao = new Date();
                hoaDon.diaChiNhanHang = "Hà Nội";
                hoaDon.thoiGianNhanHang = new Date(System.currentTimeMillis() + 3L * 24 * 60 * 60 * 1000);

                long hoaDonId = db.hoaDonDao().insert(hoaDon);

                for (GioHang_SanPham ghsp : listSP) {
                    SanPham sp = findProductById(productDetails, ghsp.maSanPham);
                    if (sp != null) {
                        SanPham_HoaDon sphd = new SanPham_HoaDon();
                        sphd.maHoaDon = (int) hoaDonId;
                        sphd.maSanPham = ghsp.maSanPham;
                        sphd.soLuong = ghsp.soLuong;
                        sphd.giaBan = sp.giaBan;
                        db.sanPhamHoaDonDao().insert(sphd);
                    }
                }

                if (maGioHang != -1) {
                    db.gioHangSPDao().clearGioHang(maGioHang);
                }

                db.setTransactionSuccessful();

                runOnUiThread(() -> {
                    Toast.makeText(this, "Tạo đơn hàng #" + orderCode + " thành công!", Toast.LENGTH_LONG).show();
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Lỗi tạo đơn hàng: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } finally {
                db.endTransaction();
            }
        }).start();
    }

    private String formatPrice(double price) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        return f.format(price) + "đ";
    }
}
