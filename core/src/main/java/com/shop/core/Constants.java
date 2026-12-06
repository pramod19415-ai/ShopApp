package com.shop.core;

public final class Constants {
    private Constants() {}

    // Change this if your customers are not in India.
    public static final String COUNTRY_CODE = "+91";

    public static final String COL_PRODUCTS = "products";
    public static final String COL_PRODUCT_IMAGES = "productImages";
    public static final String COL_ORDERS = "orders";
    public static final String COL_USERS = "users";
    public static final String COL_SHOP = "shop";
    public static final String DOC_SHOP_INFO = "info";

    public static final String STATUS_NEW = "NEW";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_OUT = "OUT_FOR_DELIVERY";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static final String PAY_UPI = "UPI";
    public static final String PAY_COD = "COD";

    public static final String PAYSTATUS_COD = "PAY_ON_DELIVERY";
    public static final String PAYSTATUS_UPI_PENDING = "UPI_PENDING";
    public static final String PAYSTATUS_UPI_PAID = "UPI_PAID";
    public static final String PAYSTATUS_UPI_FAILED = "UPI_FAILED";
    public static final String PAYSTATUS_PAID = "PAID";

    public static final String EXTRA_PRODUCT_ID = "productId";
    public static final String CHANNEL_ORDERS = "orders";
}
