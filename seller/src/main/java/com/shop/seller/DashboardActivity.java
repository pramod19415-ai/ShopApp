package com.shop.seller;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.shop.core.Constants;
import com.shop.core.Fmt;
import com.shop.core.Notifier;
import com.shop.core.Order;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvNew;
    private ListenerRegistration registration;
    private boolean firstLoad = true;
    private int notificationId = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        setTitle("Seller dashboard");

        tvNew = findViewById(R.id.tvNewOrders);
        findViewById(R.id.btnOrders).setOnClickListener(v ->
                startActivity(new Intent(this, OrdersActivity.class)));
        findViewById(R.id.btnProducts).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class)));
        findViewById(R.id.btnSettings).setOnClickListener(v ->
                startActivity(new Intent(this, ShopSettingsActivity.class)));

        Notifier.askPermission(this);

        // Alerts the owner when a new order arrives (while the app is running).
        registration = FirebaseFirestore.getInstance().collection(Constants.COL_ORDERS)
                .whereEqualTo("status", Constants.STATUS_NEW)
                .addSnapshotListener((snap, e) -> {
                    if (e != null || snap == null) return;
                    int n = snap.size();
                    tvNew.setText(n == 0 ? "No new orders" : n + (n == 1 ? " new order" : " new orders"));
                    if (!firstLoad) {
                        for (DocumentChange c : snap.getDocumentChanges()) {
                            if (c.getType() == DocumentChange.Type.ADDED) {
                                Order o = Order.fromDoc(c.getDocument());
                                Notifier.show(this, notificationId++, "New order!",
                                        o.productName + " x " + o.qty + " - " + Fmt.rupees(o.total),
                                        new Intent(this, OrdersActivity.class));
                            }
                        }
                    }
                    firstLoad = false;
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_signout) {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
