package com.shop.seller;

import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shop.core.Constants;
import com.shop.core.PhoneLoginActivity;
import com.shop.core.ShopInfo;

public class LoginActivity extends PhoneLoginActivity {

    @Override
    protected String heading() {
        return "Seller login";
    }

    /**
     * The first number that signs in to the Seller App becomes the shop owner.
     * Any other number is refused.
     */
    @Override
    protected void onLoggedIn() {
        final FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        final DocumentReference ref = FirebaseFirestore.getInstance()
                .collection(Constants.COL_SHOP).document(Constants.DOC_SHOP_INFO);

        ref.get().addOnSuccessListener(d -> {
            if (!d.exists()) {
                ShopInfo s = new ShopInfo();
                s.ownerUid = user.getUid();
                s.shopName = "My Shop";
                ref.set(s.toMap())
                        .addOnSuccessListener(x -> openDashboard())
                        .addOnFailureListener(e ->
                                signOutAndShowForm("Could not set up the shop: " + e.getMessage()));
            } else if (user.getUid().equals(d.getString("ownerUid"))) {
                openDashboard();
            } else {
                signOutAndShowForm("This mobile number is not the shop owner's account.");
            }
        }).addOnFailureListener(e ->
                signOutAndShowForm("Could not check the shop: " + e.getMessage()));
    }

    private void openDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
