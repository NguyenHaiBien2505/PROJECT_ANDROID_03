package com.example.ivymoda;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.ivymoda.DAO.DanhMucDao;
import com.example.ivymoda.DAO.SanPhamDao;
import com.example.ivymoda.Entity.DanhMuc;
import com.example.ivymoda.Entity.SanPham;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProductEditActivity extends AppCompatActivity {

    private ImageView ivProductImage;
    private TextView tvTitle;
    private TextView tvMaSanPhamLabel;
    private TextView tvMaSanPham;
    private EditText etTenSanPham;
    private EditText etMoTa;
    private EditText etGiaBan;
    private EditText etSoLuong;
    private Spinner spinnerDanhMuc;
    private Button btnHuy;
    private Button btnLuu;
    private Button btnChangeImage, btnTakePhoto;

    private AppDatabase db;
    private List<DanhMuc> danhMucList;
    private ArrayAdapter<DanhMuc> spinnerAdapter;

    private SanPham currentProduct;
    private boolean isEditMode = false;
    private Uri imageUri = null;

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
            }
        });

    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    Glide.with(this).load(imageUri).placeholder(R.drawable.placeholder).into(ivProductImage);
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), result -> {
                if (result && imageUri != null) {
                    Glide.with(this).load(imageUri).placeholder(R.drawable.placeholder).into(ivProductImage);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_edit);

        db = AppDatabase.getDatabase(this);

        initViews();
        setupClickListeners();
        loadProductData(); // Load product data first
        loadDanhMucData(); // Then load categories
    }

    private void initViews() {
        ivProductImage = findViewById(R.id.ivProductImage);
        tvTitle = findViewById(R.id.tvTitle);
        tvMaSanPhamLabel = findViewById(R.id.tvMaSanPhamLabel);
        tvMaSanPham = findViewById(R.id.tvMaSanPham);
        etTenSanPham = findViewById(R.id.etTenSanPham);
        etMoTa = findViewById(R.id.etMoTa);
        etGiaBan = findViewById(R.id.etGiaBan);
        etSoLuong = findViewById(R.id.etSoLuong);
        spinnerDanhMuc = findViewById(R.id.spinnerDanhMuc);
        btnHuy = findViewById(R.id.btnHuy);
        btnLuu = findViewById(R.id.btnLuu);
        btnChangeImage = findViewById(R.id.btnChangeImage);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
    }

    private void setupClickListeners() {
        btnHuy.setOnClickListener(v -> finish());
        btnLuu.setOnClickListener(v -> saveProduct());
        btnChangeImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndOpenCamera());
    }

    private void checkCameraPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "New Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From the Camera");
        imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        takePictureLauncher.launch(imageUri);
    }

    private void loadDanhMucData() {
        new Thread(() -> {
            DanhMucDao danhMucDao = db.danhMucDao();
            List<DanhMuc> categories = danhMucDao.getAllCategories();
            runOnUiThread(() -> {
                if (categories != null && !categories.isEmpty()) {
                    danhMucList = new ArrayList<>(categories);
                    setupSpinner();
                    // If in edit mode, now we can safely display product data
                    if (isEditMode && currentProduct != null) {
                        displayProductData();
                    }
                }
            });
        }).start();
    }

    private void setupSpinner() {
        spinnerAdapter = new ArrayAdapter<DanhMuc>(this, android.R.layout.simple_spinner_item, danhMucList) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView textView = (TextView) super.getView(position, convertView, parent);
                textView.setText(getItem(position).tenDanhMuc);
                return textView;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                TextView textView = (TextView) super.getDropDownView(position, convertView, parent);
                textView.setText(getItem(position).tenDanhMuc);
                return textView;
            }
        };
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDanhMuc.setAdapter(spinnerAdapter);
    }

    private void loadProductData() {
        if (getIntent().hasExtra("PRODUCT")) {
            isEditMode = true;
            currentProduct = (SanPham) getIntent().getSerializableExtra("PRODUCT");
            tvTitle.setText("CHỈNH SỬA SẢN PHẨM");
        } else {
            isEditMode = false;
            tvTitle.setText("THÊM SẢN PHẨM MỚI");
            tvMaSanPhamLabel.setVisibility(View.GONE);
            tvMaSanPham.setVisibility(View.GONE);
        }
    }

    private void displayProductData() {
        if (currentProduct == null) return;

        tvMaSanPham.setText(String.valueOf(currentProduct.getMaSanPham()));
        etTenSanPham.setText(currentProduct.getTenSanPham());
        etMoTa.setText(currentProduct.getMoTa());

        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        etGiaBan.setText(formatter.format(currentProduct.getGiaBan()));

        etSoLuong.setText(String.valueOf(currentProduct.getSoLuong()));

        String hinhAnh = currentProduct.getHinhAnh();
        if (hinhAnh != null && !hinhAnh.isEmpty()) {
            if (hinhAnh.startsWith("content://")) {
                imageUri = Uri.parse(hinhAnh);
                Glide.with(this).load(imageUri).placeholder(R.drawable.placeholder).into(ivProductImage);
            } else {
                int imageResId = getResources().getIdentifier(hinhAnh, "drawable", getPackageName());
                Glide.with(this).load(imageResId).placeholder(R.drawable.placeholder).into(ivProductImage);
            }
        } else {
            Glide.with(this).load(R.drawable.placeholder).into(ivProductImage);
        }

        if (danhMucList != null) {
            for (int i = 0; i < danhMucList.size(); i++) {
                if (danhMucList.get(i).getMaDanhMuc() == currentProduct.getMaDanhMuc()) {
                    spinnerDanhMuc.setSelection(i);
                    break;
                }
            }
        }
    }

    private void saveProduct() {
        if (!validateData()) return;

        if (isEditMode) {
            updateProduct();
        } else {
            createNewProduct();
        }
    }

    private boolean validateData() {
        // Simple validation
        if (etTenSanPham.getText().toString().trim().isEmpty() ||
            etGiaBan.getText().toString().trim().isEmpty() ||
            etSoLuong.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Vui lòng điền các trường bắt buộc (*)", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void updateProduct() {
        if (currentProduct == null) return;

        fillProductFromFields(currentProduct);

        new Thread(() -> {
            db.sanPhamDao().update(currentProduct);
            runOnUiThread(() -> {
                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private void createNewProduct() {
        SanPham newProduct = new SanPham();
        fillProductFromFields(newProduct);
        newProduct.setNgayTao(new Date());

        new Thread(() -> {
            db.sanPhamDao().insert(newProduct);
            runOnUiThread(() -> {
                Toast.makeText(this, "Thêm sản phẩm thành công", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private void fillProductFromFields(SanPham product) {
        product.setTenSanPham(etTenSanPham.getText().toString().trim());
        product.setMoTa(etMoTa.getText().toString().trim());
        product.setGiaBan(Double.parseDouble(etGiaBan.getText().toString().replaceAll("[.,]", "")));
        product.setSoLuong(Integer.parseInt(etSoLuong.getText().toString().trim()));
        product.setMauSac(currentProduct != null ? currentProduct.mauSac : "Trắng, Đen");
        product.setSize(currentProduct != null ? currentProduct.size : "S, M, L");
        
        DanhMuc selectedDanhMuc = (DanhMuc) spinnerDanhMuc.getSelectedItem();
        if (selectedDanhMuc != null) {
            product.setMaDanhMuc(selectedDanhMuc.maDanhMuc);
        }

        if (imageUri != null) {
            product.setHinhAnh(imageUri.toString());
        } else if (product.getHinhAnh() == null || product.getHinhAnh().isEmpty()) {
            product.setHinhAnh("placeholder");
        }
    }
}
