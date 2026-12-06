package com.shop.core;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShopInfo {
    public String ownerUid = "";
    public String shopName = "";
    public String address = "";
    public String phone = "";
    public String upiId = "";
    public List<String> pincodes = new ArrayList<>();

    public static ShopInfo fromDoc(DocumentSnapshot d) {
        ShopInfo s = new ShopInfo();
        if (d == null || !d.exists()) return s;
        s.ownerUid = str(d.getString("ownerUid"));
        s.shopName = str(d.getString("shopName"));
        s.address = str(d.getString("address"));
        s.phone = str(d.getString("phone"));
        s.upiId = str(d.getString("upiId"));
        Object raw = d.get("pincodes");
        if (raw instanceof List) {
            for (Object o : (List<?>) raw) {
                if (o != null) s.pincodes.add(String.valueOf(o).trim());
            }
        }
        return s;
    }

    private static String str(String s) {
        return s == null ? "" : s;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("ownerUid", ownerUid);
        m.put("shopName", shopName);
        m.put("address", address);
        m.put("phone", phone);
        m.put("upiId", upiId);
        m.put("pincodes", pincodes);
        return m;
    }

    public boolean delivers(String pincode) {
        return pincode != null && pincodes.contains(pincode.trim());
    }

    public String pincodesText() {
        StringBuilder sb = new StringBuilder();
        for (String p : pincodes) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(p);
        }
        return sb.toString();
    }
}
