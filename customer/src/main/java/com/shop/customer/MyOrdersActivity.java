package com.shop.customer;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shop.core.Constants;
import com.shop.core.Order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyOrdersActivity extends AppCompatActivity {

    private final List<Order> orders = new ArrayList<>();
    private OrderAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);
        setTitle("My orders");

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvOrders);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(orders);
        rv.setAdapter(adapter);

        FirebaseFirestore.getInstance().collection(Constants.COL_ORDERS)
                .whereEqualTo("customerUid", user.getUid())
                .addSnapshotListener(this, (snap, e) -> {
                    if (e != null || snap == null) return;
                    orders.clear();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        orders.add(Order.fromDoc(d));
                    }
                    Collections.sort(orders, (a, b) -> Long.compare(b.createdAt, a.createdAt));
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }
}
