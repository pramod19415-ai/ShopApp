package com.shop.seller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.shop.core.Constants;
import com.shop.core.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductsActivity extends AppCompatActivity implements SellerProductAdapter.Actions {

    private final List<Product> items = new ArrayList<>();
    private SellerProductAdapter adapter;
    private TextView tvEmpty;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);
        setTitle("Products");
        db = FirebaseFirestore.getInstance();

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SellerProductAdapter(items, this);
        rv.setAdapter(adapter);

        findViewById(R.id.btnAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddEditProductActivity.class)));

        db.collection(Constants.COL_PRODUCTS).addSnapshotListener(this, (snap, e) -> {
            if (e != null || snap == null) return;
            items.clear();
            for (DocumentSnapshot d : snap.getDocuments()) {
                items.add(Product.fromDoc(d));
            }
            Collections.sort(items, (a, b) -> Long.compare(b.createdAt, a.createdAt));
            adapter.notifyDataSetChanged();
            tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void edit(Product p) {
        Intent i = new Intent(this, AddEditProductActivity.class);
        i.putExtra(Constants.EXTRA_PRODUCT_ID, p.id);
        startActivity(i);
    }

    @Override
    public void delete(Product p) {
        final String id = p.id;
        new AlertDialog.Builder(this)
                .setTitle("Delete product?")
                .setMessage("\"" + p.name + "\" will be removed for everyone. Old orders are not affected.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    WriteBatch batch = db.batch();
                    batch.delete(db.collection(Constants.COL_PRODUCTS).document(id));
                    batch.delete(db.collection(Constants.COL_PRODUCT_IMAGES).document(id));
                    batch.commit()
                            .addOnSuccessListener(x -> Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Could not delete: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .show();
    }
}
