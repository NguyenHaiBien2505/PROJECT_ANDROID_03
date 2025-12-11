package com.example.ivymoda.DAO;
import androidx.room.*;

import com.example.ivymoda.Entity.GioHang_SanPham;

import java.util.List;

@Dao
public interface GioHang_SanPhamDao {
    @Query("SELECT * FROM GioHang_SanPham WHERE maGioHang = :maGioHang")
    List<GioHang_SanPham> getByGioHang(int maGioHang);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(GioHang_SanPham ghsp);

    @Update
    void update(GioHang_SanPham ghsp);

    @Delete
    void delete(GioHang_SanPham ghsp);

    @Query("DELETE FROM GioHang_SanPham WHERE id = :id")
    void deleteById(int id);

    @Query("UPDATE GioHang_SanPham SET soLuong = :newQuantity WHERE id = :id")
    void updateQuantity(int id, int newQuantity);

    @Query("DELETE FROM GioHang_SanPham WHERE maGioHang = :maGioHang")
    void clearGioHang(int maGioHang);

    @Query("SELECT * FROM GioHang_SanPham WHERE maGioHang = :maGioHang AND maSanPham = :maSanPham LIMIT 1")
    GioHang_SanPham getByGioHangAndSanPham(int maGioHang, int maSanPham);

    @Query("DELETE FROM GioHang_SanPham WHERE maGioHang = :maGioHang")
    void deleteByGioHang(int maGioHang);
}