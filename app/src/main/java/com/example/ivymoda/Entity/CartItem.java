package com.example.ivymoda.Entity;

import java.io.Serializable;

public class CartItem implements Serializable {

    private int maSanPham;   // ID sản phẩm trong DB
    private int maGioHang;   // ID giỏ hàng
    private int hinhAnhResId;
    private String tenSanPham;
    private String mauSac;
    private String size;
    private double giaBan;
    private int soLuong;

    public CartItem(int maSanPham, int maGioHang, int hinhAnhResId, String tenSanPham,
                    String mauSac, String size, double giaBan, int soLuong) {
        this.maSanPham = maSanPham;
        this.maGioHang = maGioHang;
        this.hinhAnhResId = hinhAnhResId;
        this.tenSanPham = tenSanPham;
        this.mauSac = mauSac;
        this.size = size;
        this.giaBan = giaBan;
        this.soLuong = soLuong;
    }

    public int getMaSanPham() { return maSanPham; }
    public int getMaGioHang() { return maGioHang; }

    public int getHinhAnhResId() { return hinhAnhResId; }
    public void setHinhAnhResId(int hinhAnhResId) { this.hinhAnhResId = hinhAnhResId; }

    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }

    public String getMauSac() { return mauSac; }
    public void setMauSac(String mauSac) { this.mauSac = mauSac; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public double getGiaBan() { return giaBan; }
    public void setGiaBan(double giaBan) { this.giaBan = giaBan; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
}
