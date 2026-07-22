package com.ecommerce.ruralmart.ui;
import android.content.Intent; import android.os.Bundle; import android.os.Handler; import androidx.appcompat.app.AppCompatActivity; import com.ecommerce.ruralmart.R; import com.ecommerce.ruralmart.util.SessionManager;
public class SplashActivity extends AppCompatActivity { @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_splash);new Handler().postDelayed(()->{startActivity(new Intent(this,new SessionManager(this).loggedIn()?MainActivity.class:LoginActivity.class));finish();},1100);} }
