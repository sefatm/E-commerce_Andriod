package com.ecommerce.ruralmart.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ecommerce.ruralmart.R;
import com.ecommerce.ruralmart.api.ApiClient;
import com.ecommerce.ruralmart.util.SessionManager;
import com.ecommerce.ruralmart.util.Ui;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText email, password;
    private MaterialButton login;
    private com.ecommerce.ruralmart.api.ApiClient api;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_auth);
        api = new com.ecommerce.ruralmart.api.ApiClient(this);
        
        ((TextView) findViewById(R.id.authTitle)).setText("Welcome Back");
        ((TextView) findViewById(R.id.authSubtitle)).setText("Sign in to continue shopping");
        
        LinearLayout f = findViewById(R.id.formContainer);
        email = com.ecommerce.ruralmart.util.Ui.input(this, f, "Email address", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        password = com.ecommerce.ruralmart.util.Ui.input(this, f, "Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        
        login = com.ecommerce.ruralmart.util.Ui.button(this, "Sign In");
        f.addView(login, new LinearLayout.LayoutParams(-1, -2));

        TextView forgot = com.ecommerce.ruralmart.util.Ui.text(this, "Forgot password?", 14, true);
        forgot.setTextColor(getColor(R.color.green_700));
        forgot.setPadding(0, 16, 0, 4);
        f.addView(forgot);
        
        TextView reg = com.ecommerce.ruralmart.util.Ui.text(this, "New to Rural Mart? Create account", 15, true);
        reg.setGravity(View.TEXT_ALIGNMENT_CENTER);
        reg.setTextColor(getColor(R.color.green_700));
        reg.setPadding(0, 28, 0, 20);
        f.addView(reg);
        
        login.setOnClickListener(v -> doLogin());
        forgot.setOnClickListener(v -> startActivity(new Intent(this, ForgotPasswordActivity.class)));
        reg.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void doLogin() {
        String e = String.valueOf(email.getText()).trim();
        String p = String.valueOf(password.getText());
        if (e.isEmpty() || p.isEmpty()) {
            com.ecommerce.ruralmart.util.Ui.toast(this, "Email and password are required");
            return;
        }
        login.setEnabled(false);
        try {
            JSONObject body = new JSONObject().put("email", e).put("password", p);
            api.post("auth/login", body, new com.ecommerce.ruralmart.api.ApiClient.Callback() {
                public void onSuccess(String s) {
                    login.setEnabled(true);
                    try {
                        JSONObject r = new JSONObject(s);
                        if (!r.optBoolean("success", true)) {
                            com.ecommerce.ruralmart.util.Ui.toast(LoginActivity.this, r.optString("message", "Login failed"));
                            return;
                        }
                        JSONObject u = r.optJSONObject("user");
                        new com.ecommerce.ruralmart.util.SessionManager(LoginActivity.this).save(u, r.optString("token"));
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finishAffinity();
                    } catch (Exception x) {
                        com.ecommerce.ruralmart.util.Ui.toast(LoginActivity.this, "Invalid server response");
                    }
                }
                public void onError(String m) {
                    login.setEnabled(true);
                    com.ecommerce.ruralmart.util.Ui.toast(LoginActivity.this, m);
                }
            });
        } catch (Exception x) {
            login.setEnabled(true);
        }
    }
}
