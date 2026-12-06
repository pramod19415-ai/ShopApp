package com.shop.seller;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;
import com.shop.core.Constants;
import com.shop.core.ImageUtil;
import com.shop.core.Product;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditProductActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String productId; // null when adding a new product

    private EditText etName;
    private EditText etDesc;
    private EditText etPrice;
    private EditText etStock;
    private SwitchCompat swActive;
    private ImageView img;
    private Button btnSave;
    private ProgressBar progress;

    private Bitmap pickedFull;
    private Bitmap pickedThumb;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ActivityResultLauncher<String> picker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);
        db = FirebaseFirestore.getInstance();
        productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        setTitle(productId == null ? "Add product" : "Edit product");

        etName = findViewById(R.id.etName);
        etDesc = findViewById(R.id.etDesc);
        etPrice = findViewById(R.id.etPrice);
        etStock = findViewById(R.id.etStock);
        swActive = findViewById(R.id.swActive);
        img = findViewById(R.id.imgPreview);
        btnSave = findViewById(R.id.btnSave);
        progress = findViewById(R.id.progress);

        picker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri == null) return;
            setBusy(true);
            io.execute(() -> {
                try {
                    final Bitmap full = ImageUtil.load(getContentResolver(), uri, 800);
                    final Bitmap thumb = ImageUtil.scaleTo(full, 240);
                    runOnUiThread(() -> {
                        pickedFull = full;
                        pickedThumb = thumb;
                        img.setImageBitmap(full);
                        setBusy(false);
                    });
                } catch (final Exception ex) {
                    runOnUiThread(() -> {
                        setBusy(false);
                        Toast.makeText(this, "Could not read that photo: " + ex.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
                }
            });
        });

        findViewById(R.id.btnPickPhoto).setOnClickListener(v -> picker.launch("image/*"));
        btnSave.setOnClickListener(v -> save());

        if (productId != null) loadExisting();
    }

    private void loadExisting() {
        db.collection(Constants.COL_PRODUCTS).document(productId).get().addOnSuccessListener(d -> {
            if (!d.exists()) {
                finish();
                return;
            }
            Product p = Product.fromDoc(d);
            etName.setText(p.name);
            etDesc.setText(p.description);
            if (p.price == Math.floor(p.price)) {
                etPrice.setText(String.valueOf((long) p.price));
            } else {
                etPrice.setText(String.valueOf(p.price));
            }
            etStock.setText(String.valueOf(p.stock));
            swActive.setChecked(p.active);
            Bitmap bm = ImageUtil.fromBase64(p.thumb);
            if (bm != null) img.setImageBitmap(bm);
        });
    }

    private void save() {
        final String name = etName.getText().toString().trim();
        final String desc = etDesc.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim();
        String stockText = etStock.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Enter the product name");
            return;
        }
        double parsedPrice;
        try {
            parsedPrice = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            etPrice.setError("Enter a valid price");
            return;
        }
        if (parsedPrice < 0) {
            etPrice.setError("Price cannot be negative");
            return;
        }
        long parsedStock;
        try {
            parsedStock = Long.parseLong(stockText);
        } catch (NumberFormatException ex) {
            etStock.setError("Enter the stock as a whole number");
            return;
        }
        if (parsedStock < 0) {
            etStock.setError("Stock cannot be negative");
            return;
        }
        if (productId == null && pickedFull == null) {
            Toast.makeText(this, "Please add a product photo.", Toast.LENGTH_SHORT).show();
            return;
        }

        final double price = parsedPrice;
        final long stock = parsedStock;
        final boolean active = swActive.isChecked();
        final Bitmap full = pickedFull;
        final Bitmap thumb = pickedThumb;

        setBusy(true);
        io.execute(() -> {
            final String thumbB64 = thumb != null ? ImageUtil.toBase64(thumb, 70) : null;
            final String fullB64 = full != null ? ImageUtil.toBase64(full, 78) : null;
            runOnUiThread(() -> write(name, desc, price, stock, active, thumbB64, fullB64));
        });
    }

    private void write(String name, String desc, double price, long stock, boolean active,
                       String thumbB64, String fullB64) {
        DocumentReference pRef = productId == null
                ? db.collection(Constants.COL_PRODUCTS).document()
                : db.collection(Constants.COL_PRODUCTS).document(productId);

        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("description", desc);
        m.put("price", price);
        m.put("stock", stock);
        m.put("active", active);
        m.put("updatedAt", System.currentTimeMillis());
        if (thumbB64 != null) m.put("thumb", thumbB64);
        if (productId == null) {
            m.put("buyCount", 0L);
            m.put("createdAt", System.currentTimeMillis());
        }

        WriteBatch batch = db.batch();
        batch.set(pRef, m, SetOptions.merge());
        if (fullB64 != null) {
            Map<String, Object> im = new HashMap<>();
            im.put("image", fullB64);
            batch.set(db.collection(Constants.COL_PRODUCT_IMAGES).document(pRef.getId()), im);
        }
        batch.commit()
                .addOnSuccessListener(x -> {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setBusy(false);
                    Toast.makeText(this, "Could not save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setBusy(boolean busy) {
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!busy);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}
