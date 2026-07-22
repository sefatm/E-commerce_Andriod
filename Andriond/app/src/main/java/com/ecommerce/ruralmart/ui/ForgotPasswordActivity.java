package com.ecommerce.ruralmart.ui;

import android.os.Bundle;
import android.text.InputType;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ecommerce.ruralmart.R;
import com.ecommerce.ruralmart.api.ApiClient;
import com.ecommerce.ruralmart.util.Ui;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

public class ForgotPasswordActivity extends AppCompatActivity {
    private ApiClient api;
    private TextInputEditText email, otp, password;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_auth);
        api = new ApiClient(this);
        ((TextView) findViewById(R.id.authTitle)).setText("Reset Password");
        ((TextView) findViewById(R.id.authSubtitle)).setText("Verify OTP from your email");
        LinearLayout f = findViewById(R.id.formContainer);
        email = Ui.input(this, f, "Email address", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        otp = Ui.input(this, f, "OTP code", InputType.TYPE_CLASS_NUMBER);
        password = Ui.input(this, f, "New password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        MaterialButton send = Ui.button(this, "Send OTP");
        MaterialButton verify = Ui.button(this, "Verify OTP");
        MaterialButton reset = Ui.button(this, "Reset Password");
        f.addView(send);
        f.addView(verify);
        f.addView(reset);
        TextView back = Ui.text(this, "Back to sign in", 15, true);
        back.setTextColor(getColor(R.color.green_700));
        f.addView(back);
        send.setOnClickListener(v -> post("auth/forgot-password", json("email", text(email)), "OTP sent to your email"));
        verify.setOnClickListener(v -> post("auth/verify-otp", json("email", text(email), "otp", text(otp)), "OTP verified"));
        reset.setOnClickListener(v -> post("auth/reset-password", json("email", text(email), "otp", text(otp), "newPassword", text(password)), "Password reset successful"));
        back.setOnClickListener(v -> finish());
    }

    private void post(String path, JSONObject body, String ok) {
        api.post(path, body, new ApiClient.Callback() {
            public void onSuccess(String s) {
                try {
                    JSONObject r = new JSONObject(s);
                    Ui.toast(ForgotPasswordActivity.this, r.optString("message", ok));
                    if (path.endsWith("reset-password")) finish();
                } catch (Exception e) {
                    Ui.toast(ForgotPasswordActivity.this, ok);
                }
            }
            public void onError(String m) {
                Ui.toast(ForgotPasswordActivity.this, m);
            }
        });
    }

    private JSONObject json(String k1, String v1) {
        try { return new JSONObject().put(k1, v1); } catch (Exception e) { return new JSONObject(); }
    }

    private JSONObject json(String k1, String v1, String k2, String v2) {
        try { return json(k1, v1).put(k2, v2); } catch (Exception e) { return new JSONObject(); }
    }

    private JSONObject json(String k1, String v1, String k2, String v2, String k3, String v3) {
        try { return json(k1, v1, k2, v2).put(k3, v3); } catch (Exception e) { return new JSONObject(); }
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
