package com.shop.core;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class Product {
    public String id = "";
    public String name = "";
    public String description = "";
    public double price = 0;
    public long stock = 0;
    public long buyCount = 0;
    public String thumb = "";      // small photo (Base64) used in lists
    public boolean active = true;  // visible to customers
    public long createdAt = 0;

    public static Product fromDoc(DocumentSnapshot d) {
        Product p = new Product();
        p.id = d.getId();
        p.name = str(d.getString("name"));
        p.description = str(d.getString("description"));
        Double price = d.getDouble("price");
        p.price = price == null ? 0 : price;
        Long stock = d.getLong("stock");
        p.stock = stock == null ? 0 : stock;
        Long buy = d.getLong("buyCount");
        p.buyCount = buy == null ? 0 : buy;
        p.thumb = str(d.getString("thumb"));
        Boolean active = d.getBoolean("active");
        p.active = active == null || active;
        Long created = d.getLong("createdAt");
        p.createdAt = created == null ? 0 : created;
        return p;
    }

    private static String str(String s) {
        return s == null ? "" : s;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("description", description);
        m.put("price", price);
        m.put("stock", stock);
        m.put("buyCount", buyCount);
        m.put("thumb", thumb);
        m.put("active", active);
        m.put("createdAt", createdAt);
        return m;
    }
}
