package com.example.ivymoda;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ivymoda.Adapter.ProductUserAdapter;
import com.example.ivymoda.Entity.SanPham;
import java.util.List;

public class MainAnhActivity extends AppCompatActivity {

    private AppDatabase appDatabase;
    private RecyclerView recyclerView;
    private ProductUserAdapter productUserAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_anh);

        // Initialize database
        appDatabase = AppDatabase.getDatabase(this);

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerProducts);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        // Load products and set adapter
        loadProducts();
    }

    private void loadProducts() {
        // Fetch products from the database
        List<SanPham> productList = appDatabase.sanPhamDao().getAll();

        // Initialize adapter with the product list
        productUserAdapter = new ProductUserAdapter(this, productList);

        // Set the adapter to the RecyclerView
        recyclerView.setAdapter(productUserAdapter);
    }
}
