package com.shop.seller;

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

public class SellerProductAdapter extends RecyclerView.Adapter<SellerProductAdapter.VH> {

    public interface Actions {
        void edit(Product p);

        void delete(Product p);
    }

    private final List<Product> items;
    private final Actions actions;
    private final LruCache<String, Bitmap> cache = new LruCache<>(80);

    public SellerProductAdapter(List<Product> items, Actions actions) {
        this.items = items;
        this.actions = actions;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Product p = items.get(position);
        h.name.setText(p.name);
        h.info.setText(Fmt.rupees(p.price) + "  |  Stock: " + p.stock + "  |  " + p.buyCount + " sold");
        h.hidden.setVisibility(p.active ? View.GONE : View.VISIBLE);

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
        h.edit.setOnClickListener(v -> actions.edit(p));
        h.delete.setOnClickListener(v -> actions.delete(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView img;
        final TextView name;
        final TextView info;
        final TextView hidden;
        final View edit;
        final View delete;

        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.imgRow);
            name = v.findViewById(R.id.tvRowName);
            info = v.findViewById(R.id.tvRowInfo);
            hidden = v.findViewById(R.id.tvRowHidden);
            edit = v.findViewById(R.id.btnRowEdit);
            delete = v.findViewById(R.id.btnRowDelete);
        }
    }
}
