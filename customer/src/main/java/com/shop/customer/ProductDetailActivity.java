package com.shop.customer;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.shop.core.Constants;
import com.shop.core.Fmt;
import com.shop.core.ImageUtil;
import com.shop.core.Product;
import com.shop.core.ShopInfo;

public class ProductDetailActivity extends AppCompatActivity {

    private String productId;
    private Product product;
    private ShopInfo shop = new ShopInfo();
    private boolean fullImageLoaded = false;

    private ImageView img;
    private TextView tvBought;
    private TextView tvName;
    private TextView tvPrice;
    private TextView tvStock;
    private TextView tvDesc;
    private TextView tvDelivery;
    private TextView tvShop;
    private Button btnBuy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        setTitle("Product details");

        productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        if (productId == null) {
            finish();
            return;
        }

        img = findViewById(R.id.imgProduct);
        tvBought = findViewById(R.id.tvBought);
        tvName = findViewById(R.id.tvName);
        tvPrice = findViewById(R.id.tvPrice);
        tvStock = findViewById(R.id.tvStock);
        tvDesc = findViewById(R.id.tvDesc);
        tvDelivery = findViewById(R.id.tvDelivery);
        tvShop = findViewById(R.id.tvShop);
        btnBuy = findViewById(R.id.btnBuy);
        btnBuy.setEnabled(false);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection(Constants.COL_SHOP).document(Constants.DOC_SHOP_INFO).get()
                .addOnSuccessListener(d -> {
                    shop = ShopInfo.fromDoc(d);
                    showShop();
                });

        db.collection(Constants.COL_PRODUCTS).document(productId)
                .addSnapshotListener(this, (d, e) -> {
                    if (e != null || d == null) return;
                    if (!d.exists()) {
                        Toast.makeText(this, "This product is no longer available.", Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }
                    product = Product.fromDoc(d);
                    showProduct();
                });

        db.collection(Constants.COL_PRODUCT_IMAGES).document(productId).get()
                .addOnSuccessListener(d -> {
                    Bitmap bm = ImageUtil.fromBase64(d.getString("image"));
                    if (bm != null) {
                        fullImageLoaded = true;
                        img.setImageBitmap(bm);
                    }
                });

        btnBuy.setOnClickListener(v -> {
            Intent i = new Intent(this, CheckoutActivity.class);
            i.putExtra(Constants.EXTRA_PRODUCT_ID, productId);
            startActivity(i);
        });
    }

    private void showProduct() {
        tvBought.setText(product.buyCount + " bought");
        tvName.setText(product.name);
        tvPrice.setText(Fmt.rupees(product.price));
        tvDesc.setText(product.description.isEmpty() ? "No description." : product.description);

        if (!fullImageLoaded) {
            Bitmap thumb = ImageUtil.fromBase64(product.thumb);
            if (thumb != null) img.setImageBitmap(thumb);
        }

        boolean available = product.active && product.stock > 0;
        if (!product.active) {
            tvStock.setText("Not available");
            tvStock.setTextColor(0xFFC62828);
        } else if (product.stock <= 0) {
            tvStock.setText("Out of stock");
            tvStock.setTextColor(0xFFC62828);
        } else {
            tvStock.setText("Stock left: " + product.stock);
            tvStock.setTextColor(product.stock <= 5 ? 0xFFEF6C00 : 0xFF2E7D32);
        }
        btnBuy.setEnabled(available);
        btnBuy.setText(available ? "Buy now" : "Currently unavailable");
    }

    private void showShop() {
        if (shop.pincodes.isEmpty()) {
            tvDelivery.setText("The shop has not set a delivery area yet. Please visit the shop to buy.");
        } else {
            tvDelivery.setText("We deliver to these PIN codes: " + shop.pincodesText()
                    + "\nOutside this area, please buy from the shop.");
        }
        StringBuilder sb = new StringBuilder(shop.shopName.isEmpty() ? "Shop" : shop.shopName);
        if (!shop.address.isEmpty()) sb.append("\n").append(shop.address);
        if (!shop.phone.isEmpty()) sb.append("\nPhone: ").append(shop.phone);
        tvShop.setText(sb.toString());
    }
}
