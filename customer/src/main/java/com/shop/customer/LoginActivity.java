package com.shop.customer;

import android.content.Intent;

import com.shop.core.PhoneLoginActivity;

public class LoginActivity extends PhoneLoginActivity {

    @Override
    protected String heading() {
        return "Welcome";
    }

    @Override
    protected void onLoggedIn() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
