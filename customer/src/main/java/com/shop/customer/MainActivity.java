package com.shop.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.shop.core.Constants;
import com.shop.core.Notifier;
import com.shop.core.Product;
import com.shop.core.ShopInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<Product> items = new ArrayList<>();
    private ProductAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;
    private FirebaseFirestore db;
    private ListenerRegistration registration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = FirebaseFirestore.getInstance();
        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);

        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(items, p -> {
            Intent i = new Intent(MainActivity.this, ProductDetailActivity.class);
            i.putExtra(Constants.EXTRA_PRODUCT_ID, p.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);

        Notifier.askPermission(this);

        db.collection(Constants.COL_SHOP).document(Constants.DOC_SHOP_INFO).get()
                .addOnSuccessListener(d -> {
                    ShopInfo s = ShopInfo.fromDoc(d);
                    if (!s.shopName.isEmpty()) setTitle(s.shopName);
                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        registration = db.collection(Constants.COL_PRODUCTS)
                .whereEqualTo("active", true)
                .addSnapshotListener((snap, e) -> {
                    progress.setVisibility(View.GONE);
                    if (e != null || snap == null) {
                        Toast.makeText(MainActivity.this, "Could not load products. Check your internet.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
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
    protected void onStop() {
        super.onStop();
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_orders) {
            startActivity(new Intent(this, MyOrdersActivity.class));
            return true;
        }
        if (id == R.id.action_signout) {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
