package com.shop.customer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shop.core.Constants;
import com.shop.core.Fmt;
import com.shop.core.Order;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {

    private final List<Order> items;

    public OrderAdapter(List<Order> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = items.get(position);
        h.title.setText(o.productName + " x " + o.qty);
        h.status.setText(Fmt.statusLabel(o.status));
        if (Constants.STATUS_DELIVERED.equals(o.status)) {
            h.status.setTextColor(0xFF2E7D32);
        } else if (Constants.STATUS_CANCELLED.equals(o.status)) {
            h.status.setTextColor(0xFFC62828);
        } else {
            h.status.setTextColor(0xFF1565C0);
        }
        h.total.setText("Total: " + Fmt.rupees(o.total));
        h.pay.setText(Fmt.payLabel(o.paymentMethod, o.paymentStatus));
        h.address.setText(o.address + " - " + o.pincode);
        h.date.setText("Order #" + Fmt.shortId(o.id) + "  " + Fmt.date(o.createdAt));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView status;
        final TextView total;
        final TextView pay;
        final TextView address;
        final TextView date;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvOrderTitle);
            status = v.findViewById(R.id.tvOrderStatus);
            total = v.findViewById(R.id.tvOrderTotal);
            pay = v.findViewById(R.id.tvOrderPay);
            address = v.findViewById(R.id.tvOrderAddress);
            date = v.findViewById(R.id.tvOrderDate);
        }
    }
}
