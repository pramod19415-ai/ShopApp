package com.shop.seller;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shop.core.Constants;
import com.shop.core.Fmt;
import com.shop.core.Order;

import java.util.List;

public class SellerOrderAdapter extends RecyclerView.Adapter<SellerOrderAdapter.VH> {

    public interface Actions {
        void advance(Order o);

        void markPaid(Order o);

        void cancel(Order o);
    }

    private final List<Order> items;
    private final Actions actions;

    public SellerOrderAdapter(List<Order> items, Actions actions) {
        this.items = items;
        this.actions = actions;
    }

    /** The next step for an order, or null when there is none. */
    public static String nextStatus(String status) {
        if (Constants.STATUS_NEW.equals(status)) return Constants.STATUS_CONFIRMED;
        if (Constants.STATUS_CONFIRMED.equals(status)) return Constants.STATUS_OUT;
        if (Constants.STATUS_OUT.equals(status)) return Constants.STATUS_DELIVERED;
        return null;
    }

    private static String advanceLabel(String status) {
        if (Constants.STATUS_NEW.equals(status)) return "Confirm";
        if (Constants.STATUS_CONFIRMED.equals(status)) return "Out for delivery";
        if (Constants.STATUS_OUT.equals(status)) return "Delivered";
        return "";
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Order o = items.get(position);
        h.title.setText(o.productName + " x " + o.qty + "  =  " + Fmt.rupees(o.total));
        h.status.setText(Fmt.statusLabel(o.status));
        if (Constants.STATUS_NEW.equals(o.status)) {
            h.status.setTextColor(0xFFEF6C00);
        } else if (Constants.STATUS_DELIVERED.equals(o.status)) {
            h.status.setTextColor(0xFF2E7D32);
        } else if (Constants.STATUS_CANCELLED.equals(o.status)) {
            h.status.setTextColor(0xFFC62828);
        } else {
            h.status.setTextColor(0xFF1565C0);
        }
        h.customer.setText(o.customerName + "  -  " + o.contact + "  (tap to call)");
        h.customer.setOnClickListener(v -> {
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + o.contact));
            v.getContext().startActivity(dial);
        });
        h.address.setText(o.address + " - " + o.pincode);
        h.pay.setText(Fmt.payLabel(o.paymentMethod, o.paymentStatus));
        h.date.setText("Order #" + Fmt.shortId(o.id) + "  " + Fmt.date(o.createdAt));

        boolean closed = Constants.STATUS_DELIVERED.equals(o.status) || Constants.STATUS_CANCELLED.equals(o.status);
        boolean paid = Constants.PAYSTATUS_UPI_PAID.equals(o.paymentStatus) || Constants.PAYSTATUS_PAID.equals(o.paymentStatus);

        String next = nextStatus(o.status);
        h.advance.setVisibility(next == null ? View.GONE : View.VISIBLE);
        h.advance.setText(advanceLabel(o.status));
        h.advance.setOnClickListener(v -> actions.advance(o));

        boolean cancelled = Constants.STATUS_CANCELLED.equals(o.status);
        h.paid.setVisibility(paid || cancelled ? View.GONE : View.VISIBLE);
        h.paid.setOnClickListener(v -> actions.markPaid(o));

        h.cancel.setVisibility(closed ? View.GONE : View.VISIBLE);
        h.cancel.setOnClickListener(v -> actions.cancel(o));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView status;
        final TextView customer;
        final TextView address;
        final TextView pay;
        final TextView date;
        final Button advance;
        final Button paid;
        final Button cancel;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvRowTitle);
            status = v.findViewById(R.id.tvRowStatus);
            customer = v.findViewById(R.id.tvRowCustomer);
            address = v.findViewById(R.id.tvRowAddress);
            pay = v.findViewById(R.id.tvRowPay);
            date = v.findViewById(R.id.tvRowDate);
            advance = v.findViewById(R.id.btnAdvance);
            paid = v.findViewById(R.id.btnPaid);
            cancel = v.findViewById(R.id.btnCancelOrder);
        }
    }
}
