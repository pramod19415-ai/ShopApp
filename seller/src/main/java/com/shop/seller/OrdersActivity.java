package com.shop.seller;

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
import com.shop.core.Constants;
import com.shop.core.Order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrdersActivity extends AppCompatActivity implements SellerOrderAdapter.Actions {

    private final List<Order> orders = new ArrayList<>();
    private SellerOrderAdapter adapter;
    private TextView tvEmpty;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);
        setTitle("Orders");
        db = FirebaseFirestore.getInstance();

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvOrders);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SellerOrderAdapter(orders, this);
        rv.setAdapter(adapter);

        db.collection(Constants.COL_ORDERS).addSnapshotListener(this, (snap, e) -> {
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

    @Override
    public void advance(Order o) {
        String next = SellerOrderAdapter.nextStatus(o.status);
        if (next == null) return;
        update(o, "status", next);
    }

    @Override
    public void markPaid(Order o) {
        update(o, "paymentStatus", Constants.PAYSTATUS_PAID);
    }

    @Override
    public void cancel(Order o) {
        final Order order = o;
        new AlertDialog.Builder(this)
                .setTitle("Cancel this order?")
                .setMessage("The customer will see it as cancelled. Remember to add the stock back "
                        + "to the product if the item was not sent.")
                .setNegativeButton("No", null)
                .setPositiveButton("Cancel order", (dialog, which) ->
                        update(order, "status", Constants.STATUS_CANCELLED))
                .show();
    }

    private void update(Order o, String field, String value) {
        db.collection(Constants.COL_ORDERS).document(o.id).update(field, value)
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not update: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
