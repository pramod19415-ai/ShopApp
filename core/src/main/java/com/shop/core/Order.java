package com.shop.core;

import com.google.firebase.firestore.DocumentSnapshot;

public class Order {
    public String id = "";
    public String customerUid = "";
    public String customerName = "";
    public String contact = "";
    public String email = "";
    public String address = "";
    public String pincode = "";
    public String productId = "";
    public String productName = "";
    public double unitPrice = 0;
    public long qty = 1;
    public double total = 0;
    public String paymentMethod = Constants.PAY_COD;
    public String paymentStatus = Constants.PAYSTATUS_COD;
    public String status = Constants.STATUS_NEW;
    public long createdAt = 0;

    public static Order fromDoc(DocumentSnapshot d) {
        Order o = new Order();
        o.id = d.getId();
        o.customerUid = str(d.getString("customerUid"));
        o.customerName = str(d.getString("customerName"));
        o.contact = str(d.getString("contact"));
        o.email = str(d.getString("email"));
        o.address = str(d.getString("address"));
        o.pincode = str(d.getString("pincode"));
        o.productId = str(d.getString("productId"));
        o.productName = str(d.getString("productName"));
        Double unit = d.getDouble("unitPrice");
        o.unitPrice = unit == null ? 0 : unit;
        Long qty = d.getLong("qty");
        o.qty = qty == null ? 1 : qty;
        Double total = d.getDouble("total");
        o.total = total == null ? 0 : total;
        o.paymentMethod = str(d.getString("paymentMethod"));
        o.paymentStatus = str(d.getString("paymentStatus"));
        o.status = str(d.getString("status"));
        Long created = d.getLong("createdAt");
        o.createdAt = created == null ? 0 : created;
        return o;
    }

    private static String str(String s) {
        return s == null ? "" : s;
    }
}
