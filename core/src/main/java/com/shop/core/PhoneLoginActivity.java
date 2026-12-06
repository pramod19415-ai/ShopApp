package com.shop.core;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

/** Phone number + OTP sign-in. Each app extends this and decides what happens after login. */
public abstract class PhoneLoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private String verificationId;
    private EditText etPhone;
    private EditText etOtp;
    private Button btnSend;
    private Button btnVerify;
    private TextView tvStatus;
    private View otpGroup;
    private ProgressBar progress;

    /** Called when the user is signed in. The subclass opens the next screen. */
    protected abstract void onLoggedIn();

    /** Title shown above the phone number box. */
    protected abstract String heading();

    private final PhoneAuthProvider.OnVerificationStateChangedCallbacks callbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                @Override
                public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                    signIn(credential);
                }

                @Override
                public void onVerificationFailed(@NonNull FirebaseException e) {
                    setBusy(false, "Could not send the OTP: " + e.getMessage());
                }

                @Override
                public void onCodeSent(@NonNull String id,
                                       @NonNull PhoneAuthProvider.ForceResendingToken token) {
                    verificationId = id;
                    otpGroup.setVisibility(View.VISIBLE);
                    setBusy(false, "OTP sent. Enter it below.");
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phone_login);
        auth = FirebaseAuth.getInstance();

        TextView tvTitle = findViewById(R.id.tvLoginTitle);
        etPhone = findViewById(R.id.etPhone);
        etOtp = findViewById(R.id.etOtp);
        btnSend = findViewById(R.id.btnSendOtp);
        btnVerify = findViewById(R.id.btnVerifyOtp);
        tvStatus = findViewById(R.id.tvLoginStatus);
        otpGroup = findViewById(R.id.otpGroup);
        progress = findViewById(R.id.loginProgress);

        tvTitle.setText(heading());
        btnSend.setOnClickListener(v -> sendCode());
        btnVerify.setOnClickListener(v -> verifyCode());

        if (auth.getCurrentUser() != null) {
            setBusy(true, "Signing in...");
            onLoggedIn();
        }
    }

    /** Subclasses call this when a signed-in user is not allowed to continue. */
    protected void signOutAndShowForm(String message) {
        auth.signOut();
        verificationId = null;
        otpGroup.setVisibility(View.GONE);
        setBusy(false, message);
    }

    private void sendCode() {
        String phone = etPhone.getText().toString().trim();
        if (phone.length() != 10) {
            etPhone.setError("Enter your 10-digit mobile number");
            return;
        }
        setBusy(true, "Sending OTP...");
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(Constants.COUNTRY_CODE + phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks)
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyCode() {
        String code = etOtp.getText().toString().trim();
        if (code.length() != 6 || verificationId == null) {
            etOtp.setError("Enter the 6-digit OTP");
            return;
        }
        signIn(PhoneAuthProvider.getCredential(verificationId, code));
    }

    private void signIn(PhoneAuthCredential credential) {
        setBusy(true, "Verifying...");
        auth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                onLoggedIn();
            } else {
                String why = task.getException() != null ? task.getException().getMessage() : "unknown error";
                setBusy(false, "Sign-in failed: " + why);
            }
        });
    }

    private void setBusy(boolean busy, String message) {
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        btnSend.setEnabled(!busy);
        btnVerify.setEnabled(!busy);
        tvStatus.setText(message);
    }
}
