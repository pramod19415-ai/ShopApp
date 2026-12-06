package com.shop.core;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class Fmt {
    private Fmt() {}

    public static String rupees(double v) {
        if (v == Math.floor(v)) {
            return "\u20B9" + String.format(Locale.US, "%,.0f", v);
        }
        return "\u20B9" + String.format(Locale.US, "%,.2f", v);
    }

    public static String date(long millis) {
        if (millis <= 0) return "";
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date(millis));
    }

    public static String shortId(String id) {
        if (id == null) return "";
        return id.length() <= 6 ? id.toUpperCase(Locale.US) : id.substring(0, 6).toUpperCase(Locale.US);
    }

    public static String statusLabel(String status) {
        if (Constants.STATUS_NEW.equals(status)) return "Order placed";
        if (Constants.STATUS_CONFIRMED.equals(status)) return "Confirmed";
        if (Constants.STATUS_OUT.equals(status)) return "Out for delivery";
        if (Constants.STATUS_DELIVERED.equals(status)) return "Delivered";
        if (Constants.STATUS_CANCELLED.equals(status)) return "Cancelled";
        return status;
    }

    public static String payLabel(String method, String payStatus) {
        if (Constants.PAY_UPI.equals(method)) {
            if (Constants.PAYSTATUS_UPI_PAID.equals(payStatus) || Constants.PAYSTATUS_PAID.equals(payStatus)) {
                return "UPI - paid";
            }
            if (Constants.PAYSTATUS_UPI_FAILED.equals(payStatus)) return "UPI - not completed";
            return "UPI - waiting for payment";
        }
        if (Constants.PAYSTATUS_PAID.equals(payStatus)) return "Cash on delivery - paid";
        return "Cash on delivery";
    }
}
