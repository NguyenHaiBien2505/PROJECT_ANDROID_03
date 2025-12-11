package com.example.ivymoda.Entity;
import androidx.room.*;

@Entity(tableName = "GioHang_SanPham",
        indices = {@Index(value = {"maGioHang", "maSanPham"}, unique = true)},
        foreignKeys = {
                @ForeignKey(entity = GioHang.class, parentColumns = "maGioHang", childColumns = "maGioHang", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = SanPham.class, parentColumns = "maSanPham", childColumns = "maSanPham", onDelete = ForeignKey.CASCADE)
        })
public class GioHang_SanPham {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(index = true)
    public int maGioHang;

    @ColumnInfo(index = true)
    public int maSanPham;

    public int soLuong = 1;
}