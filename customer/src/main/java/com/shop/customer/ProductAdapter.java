package com.shop.customer;

import android.graphics.Bitmap;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shop.core.Fmt;
import com.shop.core.ImageUtil;
import com.shop.core.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    public interface OnProductClick {
        void onClick(Product p);
    }

    private final List<Product> items;
    private final OnProductClick listener;
    private final LruCache<String, Bitmap> cache = new LruCache<>(80);

    public ProductAdapter(List<Product> items, OnProductClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Product p = items.get(position);
        h.name.setText(p.name);
        h.price.setText(Fmt.rupees(p.price));
        if (p.stock <= 0) {
            h.stock.setText("Out of stock");
            h.stock.setTextColor(0xFFC62828);
        } else if (p.stock <= 5) {
            h.stock.setText("Only " + p.stock + " left");
            h.stock.setTextColor(0xFFEF6C00);
        } else {
            h.stock.setText("In stock");
            h.stock.setTextColor(0xFF2E7D32);
        }

        String key = p.id + ":" + p.thumb.hashCode();
        Bitmap bm = cache.get(key);
        if (bm == null) {
            bm = ImageUtil.fromBase64(p.thumb);
            if (bm != null) cache.put(key, bm);
        }
        if (bm != null) {
            h.img.setImageBitmap(bm);
        } else {
            h.img.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView img;
        final TextView name;
        final TextView price;
        final TextView stock;

        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.imgThumb);
            name = v.findViewById(R.id.tvName);
            price = v.findViewById(R.id.tvPrice);
            stock = v.findViewById(R.id.tvStock);
        }
    }
}
