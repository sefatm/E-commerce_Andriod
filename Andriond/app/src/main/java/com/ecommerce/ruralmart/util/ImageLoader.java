package com.ecommerce.ruralmart.util;
import android.graphics.Bitmap; import android.graphics.BitmapFactory; import android.os.Handler; import android.os.Looper; import android.widget.ImageView;
import java.net.URL; import java.util.concurrent.*;
public final class ImageLoader { private static final ExecutorService IO=Executors.newFixedThreadPool(3); private static final Handler MAIN=new Handler(Looper.getMainLooper()); private ImageLoader(){}
 public static void load(String url, ImageView view, int placeholder){ view.setImageResource(placeholder); if(url==null||url.isEmpty())return; IO.execute(()->{ try{ Bitmap b=BitmapFactory.decodeStream(new URL(url).openStream()); if(b!=null) MAIN.post(()->view.setImageBitmap(b)); }catch(Exception ignored){} }); }
}
