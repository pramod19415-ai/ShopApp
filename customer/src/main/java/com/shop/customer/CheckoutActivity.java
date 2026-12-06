package com.shop.customer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.SetOptions;
import com.shop.core.Constants;
import com.shop.core.Fmt;
import com.shop.core.Notifier;
import com.shop.core.Product;
import com.shop.core.ShopInfo;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String productId;
    private Product product;
    private ShopInfo shop = new ShopInfo();
    private int qty = 1;
    private String pendingOrderId;

    private TextView tvSummary;
    private TextView tvQty;
    private TextView tvTotal;
    private EditText etName;
    private EditText etContact;
    private EditText etAddress;
    private EditText etPincode;
    private EditText etEmail;
    private RadioButton rbUpi;
    private RadioButton rbCod;
    private Button btnPlace;
    private ProgressBar progress;

    private ActivityResultLauncher<Intent> upiLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        setTitle("Checkout");

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        if (productId == null) {
            finish();
            return;
        }

        tvSummary = findViewById(R.id.tvSummary);
        tvQty = findViewById(R.id.tvQty);
        tvTotal = findViewById(R.id.tvTotal);
        etName = findViewById(R.id.etName);
        etContact = findViewById(R.id.etContact);
        etAddress = findViewById(R.id.etAddress);
        etPincode = findViewById(R.id.etPincode);
        etEmail = findViewById(R.id.etEmail);
        rbUpi = findViewById(R.id.rbUpi);
        rbCod = findViewById(R.id.rbCod);
        btnPlace = findViewById(R.id.btnPlace);
        progress = findViewById(R.id.progress);

        upiLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            String text = "";
            Intent data = result.getData();
            if (data != null) {
                String response = data.getStringExtra("response");
                String status = data.getStringExtra("Status");
                text = (response == null ? "" : response) + " " + (status == null ? "" : status);
            }
            finishUpi(text.toLowerCase(Locale.US).contains("success"));
        });

        findViewById(R.id.btnMinus).setOnClickListener(v -> {
            if (qty > 1) {
                qty--;
                updateSummary();
            }
        });
        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            if (product != null && qty < product.stock && qty < 99) {
                qty++;
                updateSummary();
            }
        });
        btnPlace.setOnClickListener(v -> placeOrder());

        prefillFromProfile();

        db.collection(Constants.COL_SHOP).document(Constants.DOC_SHOP_INFO).get()
                .addOnSuccessListener(d -> {
                    shop = ShopInfo.fromDoc(d);
                    if (shop.upiId.isEmpty()) {
                        rbUpi.setEnabled(false);
                        rbUpi.setText("UPI (not available at this shop)");
                        rbCod.setChecked(true);
                    }
                });

        db.collection(Constants.COL_PRODUCTS).document(productId).get()
                .addOnSuccessListener(d -> {
                    if (!d.exists()) {
                        Toast.makeText(this, "This product is no longer available.", Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }
                    product = Product.fromDoc(d);
                    updateSummary();
                });
    }

    private void prefillFromProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        String phone = user.getPhoneNumber();
        if (phone != null && phone.startsWith(Constants.COUNTRY_CODE)) {
            etContact.setText(phone.substring(Constants.COUNTRY_CODE.length()));
        }
        db.collection(Constants.COL_USERS).document(user.getUid()).get().addOnSuccessListener(d -> {
            if (!d.exists()) return;
            setIfPresent(etName, d.getString("name"));
            setIfPresent(etContact, d.getString("contact"));
            setIfPresent(etAddress, d.getString("address"));
            setIfPresent(etPincode, d.getString("pincode"));
            setIfPresent(etEmail, d.getString("email"));
        });
    }

    private void setIfPresent(EditText et, String value) {
        if (value != null && !value.isEmpty()) et.setText(value);
    }

    private void updateSummary() {
        if (product == null) return;
        tvSummary.setText(product.name + "\n" + Fmt.rupees(product.price) + " each");
        tvQty.setText(String.valueOf(qty));
        tvTotal.setText("Total: " + Fmt.rupees(product.price * qty));
    }

    private void placeOrder() {
        if (product == null) {
            Toast.makeText(this, "Please wait, loading the product...", Toast.LENGTH_SHORT).show();
            return;
        }
        final String name = etName.getText().toString().trim();
        final String contact = etContact.getText().toString().trim();
        final String address = etAddress.getText().toString().trim();
        final String pin = etPincode.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Enter your name");
            return;
        }
        if (contact.length() != 10) {
            etContact.setError("Enter a 10-digit contact number");
            return;
        }
        if (address.length() < 8) {
            etAddress.setError("Enter your full delivery address");
            return;
        }
        if (pin.length() != 6) {
            etPincode.setError("Enter the 6-digit PIN code");
            return;
        }
        if (!shop.delivers(pin)) {
            showOutsideArea(pin);
            return;
        }
        final FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please sign in again.", Toast.LENGTH_LONG).show();
            return;
        }

        final boolean upi = rbUpi.isChecked();
        final int q = qty;
        final DocumentReference pRef = db.collection(Constants.COL_PRODUCTS).document(productId);
        final DocumentReference oRef = db.collection(Constants.COL_ORDERS).document();
        final double[] total = new double[1];

        setBusy(true);
        db.runTransaction(tr -> {
            DocumentSnapshot snap = tr.get(pRef);
            if (!snap.exists()) {
                throw new FirebaseFirestoreException("This product is no longer available.",
                        FirebaseFirestoreException.Code.INVALID_ARGUMENT);
            }
            Product p = Product.fromDoc(snap);
            if (!p.active) {
                throw new FirebaseFirestoreException("This product is not available right now.",
                        FirebaseFirestoreException.Code.INVALID_ARGUMENT);
            }
            if (p.stock < q) {
                throw new FirebaseFirestoreException("Only " + p.stock + " left in stock. Please reduce the quantity.",
                        FirebaseFirestoreException.Code.INVALID_ARGUMENT);
            }
            total[0] = p.price * q;

            tr.update(pRef, "stock", p.stock - q, "buyCount", p.buyCount + q);

            Map<String, Object> o = new HashMap<>();
            o.put("customerUid", user.getUid());
            o.put("customerName", name);
            o.put("contact", contact);
            o.put("email", email);
            o.put("address", address);
            o.put("pincode", pin);
            o.put("productId", p.id);
            o.put("productName", p.name);
            o.put("unitPrice", p.price);
            o.put("qty", (long) q);
            o.put("total", total[0]);
            o.put("paymentMethod", upi ? Constants.PAY_UPI : Constants.PAY_COD);
            o.put("paymentStatus", upi ? Constants.PAYSTATUS_UPI_PENDING : Constants.PAYSTATUS_COD);
            o.put("status", Constants.STATUS_NEW);
            o.put("createdAt", System.currentTimeMillis());
            tr.set(oRef, o);
            return null;
        }).addOnSuccessListener(ignored -> {
            Map<String, Object> profile = new HashMap<>();
            profile.put("name", name);
            profile.put("contact", contact);
            profile.put("address", address);
            profile.put("pincode", pin);
            profile.put("email", email);
            db.collection(Constants.COL_USERS).document(user.getUid()).set(profile, SetOptions.merge());

            Notifier.show(this, 100, "Order placed",
                    "Your order #" + Fmt.shortId(oRef.getId()) + " has been placed.",
                    new Intent(this, MyOrdersActivity.class));

            if (upi) {
                startUpi(oRef.getId(), total[0]);
            } else {
                Toast.makeText(this, "Order placed! Pay on delivery.", Toast.LENGTH_LONG).show();
                goToOrders();
            }
        }).addOnFailureListener(e -> {
            setBusy(false);
            String msg = e.getMessage() == null ? "Could not place the order." : e.getMessage();
            if (msg.contains("PERMISSION_DENIED")) msg = "The order was not allowed. Please try again.";
            new AlertDialog.Builder(this).setTitle("Order not placed").setMessage(msg)
                    .setPositiveButton("OK", null).show();
        });
    }

    private void startUpi(String orderId, double total) {
        pendingOrderId = orderId;
        Uri uri = new Uri.Builder().scheme("upi").authority("pay")
                .appendQueryParameter("pa", shop.upiId)
                .appendQueryParameter("pn", shop.shopName.isEmpty() ? "Shop" : shop.shopName)
                .appendQueryParameter("tn", "Order " + Fmt.shortId(orderId))
                .appendQueryParameter("am", String.format(Locale.US, "%.2f", total))
                .appendQueryParameter("cu", "INR")
                .build();
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        try {
            upiLauncher.launch(Intent.createChooser(intent, "Pay with"));
        } catch (Exception e) {
            finishUpi(false);
        }
    }

    private void finishUpi(boolean paid) {
        if (pendingOrderId != null) {
            db.collection(Constants.COL_ORDERS).document(pendingOrderId)
                    .update("paymentStatus", paid ? Constants.PAYSTATUS_UPI_PAID : Constants.PAYSTATUS_UPI_FAILED);
        }
        Toast.makeText(this, paid ? "Payment done. Order placed!"
                : "Order placed, but the UPI payment was not completed. Please pay the shop or on delivery.",
                Toast.LENGTH_LONG).show();
        goToOrders();
    }

    private void goToOrders() {
        startActivity(new Intent(this, MyOrdersActivity.class));
        finish();
    }

    private void showOutsideArea(String pin) {
        StringBuilder sb = new StringBuilder();
        sb.append("We do not deliver to PIN code ").append(pin).append(" yet.\n\n");
        sb.append("Please visit the shop to buy this item:\n\n");
        sb.append(shop.shopName.isEmpty() ? "Shop" : shop.shopName);
        if (!shop.address.isEmpty()) sb.append("\n").append(shop.address);
        if (!shop.phone.isEmpty()) sb.append("\nPhone: ").append(shop.phone);
        new AlertDialog.Builder(this).setTitle("Delivery not available")
                .setMessage(sb.toString()).setPositiveButton("OK", null).show();
    }

    private void setBusy(boolean busy) {
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        btnPlace.setEnabled(!busy);
    }
}
