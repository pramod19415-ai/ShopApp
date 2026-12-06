package com.shop.seller;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shop.core.Constants;
import com.shop.core.ShopInfo;

import java.util.ArrayList;
import java.util.List;

public class ShopSettingsActivity extends AppCompatActivity {

    private EditText etShopName;
    private EditText etAddress;
    private EditText etPhone;
    private EditText etUpi;
    private EditText etPincodes;
    private DocumentReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_settings);
        setTitle("Shop and delivery settings");

        etShopName = findViewById(R.id.etShopName);
        etAddress = findViewById(R.id.etShopAddress);
        etPhone = findViewById(R.id.etShopPhone);
        etUpi = findViewById(R.id.etUpi);
        etPincodes = findViewById(R.id.etPincodes);

        ref = FirebaseFirestore.getInstance().collection(Constants.COL_SHOP).document(Constants.DOC_SHOP_INFO);
        ref.get().addOnSuccessListener(d -> {
            ShopInfo s = ShopInfo.fromDoc(d);
            etShopName.setText(s.shopName);
            etAddress.setText(s.address);
            etPhone.setText(s.phone);
            etUpi.setText(s.upiId);
            etPincodes.setText(s.pincodesText());
        });

        findViewById(R.id.btnSaveSettings).setOnClickListener(v -> save());
    }

    private void save() {
        String name = etShopName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String upi = etUpi.getText().toString().trim();
        String raw = etPincodes.getText().toString().trim();

        if (name.isEmpty()) {
            etShopName.setError("Enter the shop name");
            return;
        }
        if (!upi.isEmpty() && !upi.contains("@")) {
            etUpi.setError("A UPI ID looks like name@bank");
            return;
        }
        List<String> pins = new ArrayList<>();
        if (!raw.isEmpty()) {
            for (String part : raw.split("[,\\s]+")) {
                if (part.isEmpty()) continue;
                if (!part.matches("[0-9]{6}")) {
                    etPincodes.setError(part + " is not a 6-digit PIN code");
                    return;
                }
                if (!pins.contains(part)) pins.add(part);
            }
        }

        ref.update("shopName", name, "address", address, "phone", phone, "upiId", upi, "pincodes", pins)
                .addOnSuccessListener(x -> {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not save: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
