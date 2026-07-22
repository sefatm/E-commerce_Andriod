package com.ecommerce.ruralmart.ui;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ecommerce.ruralmart.R;
import com.ecommerce.ruralmart.api.ApiClient;
import com.ecommerce.ruralmart.util.CartStore;
import com.ecommerce.ruralmart.util.ImageLoader;
import com.ecommerce.ruralmart.util.SessionManager;
import com.ecommerce.ruralmart.util.Ui;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private FrameLayout content;
    private ApiClient api;
    private SessionManager session;
    private CartStore cart;
    private MaterialToolbar toolbar;
    private final Set<Long> savedProductIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        api = new ApiClient(this);
        session = new SessionManager(this);
        cart = new CartStore(this);
        toolbar = findViewById(R.id.toolbar);
        content = findViewById(R.id.content);
        
        toolbar.getMenu().add("Seller Center").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        toolbar.setOnMenuItemClickListener(item -> {
            openSeller();
            return true;
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) showHome();
            else if (id == R.id.nav_cart) showCart();
            else if (id == R.id.nav_orders) showOrders();
            else showAccount();
            return true;
        });
        showHome();
    }

    private void set(View v) {
        content.removeAllViews();
        content.addView(v, new FrameLayout.LayoutParams(-1, -1));
    }

    private void openSeller() {
        if (session.isSeller()) startActivity(new Intent(this, SellerActivity.class));
        else showSellerApply();
    }

    private void showHome() {
        toolbar.setTitle("Rural Mart");
        LinearLayout root = Ui.vertical(this);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 24));
        root.addView(homeHero());

        MaterialCardView searchCard = Ui.card(this);
        searchCard.setCardElevation(Ui.dp(this, 3));
        searchCard.setRadius(Ui.dp(this, 20));
        LinearLayout searchBox = Ui.vertical(this);
        searchBox.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 14));
        TextView searchTitle = Ui.text(this, "Find village-fresh products", 18, true);
        searchTitle.setTextColor(getColor(R.color.green_900));
        searchBox.addView(searchTitle);
        searchBox.addView(Ui.text(this, "Search rice, honey, vegetables, crafts and more.", 13, false));
        TextInputEditText search = Ui.input(this, searchBox, "Search products", InputType.TYPE_CLASS_TEXT);
        MaterialButton searchBtn = Ui.button(this, "Search Products");
        searchBtn.setCornerRadius(Ui.dp(this, 12));
        searchBox.addView(searchBtn);
        searchCard.addView(searchBox);
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, -2);
        searchParams.setMargins(0, 0, 0, Ui.dp(this, 18));
        root.addView(searchCard, searchParams);

        LinearLayout products = Ui.vertical(this);
        products.setPadding(0, 0, 0, 0);
        root.addView(categoryRail(products));

        TextView heading = Ui.text(this, "Today at Rural Mart", 22, true);
        heading.setTextColor(getColor(R.color.green_900));
        heading.setPadding(0, 0, 0, Ui.dp(this, 2));
        root.addView(heading);
        TextView sub = Ui.text(this, "Approved fresh products from local sellers.", 14, false);
        sub.setTextColor(getColor(R.color.text_secondary));
        sub.setPadding(0, 0, 0, Ui.dp(this, 10));
        root.addView(sub);

        root.addView(products);
        
        loadWishlistState(() -> loadProducts(products, ""));
        searchBtn.setOnClickListener(v -> loadProducts(products, String.valueOf(search.getText()).trim()));
        set(Ui.scroll(this, root));
    }

    private View homeHero() {
        MaterialCardView card = new MaterialCardView(this);
        card.setRadius(Ui.dp(this, 24));
        card.setCardElevation(Ui.dp(this, 5));
        card.setCardBackgroundColor(getColor(R.color.green_900));
        card.setStrokeWidth(0);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(Ui.dp(this, 20), Ui.dp(this, 20), Ui.dp(this, 20), Ui.dp(this, 18));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#063D1E"), Color.parseColor("#118447")});
        bg.setCornerRadius(Ui.dp(this, 24));
        body.setBackground(bg);

        TextView badge = Ui.text(this, "FARMERS - ARTISANS - HOMES", 11, true);
        badge.setTextColor(Color.parseColor("#D9F99D"));
        badge.setLetterSpacing(0.08f);
        body.addView(badge);

        TextView title = Ui.text(this, "Fresh Rural Market\nin Your Pocket", 30, true);
        title.setTextColor(Color.WHITE);
        title.setLineSpacing(0, 0.94f);
        title.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        body.addView(title);

        TextView copy = Ui.text(this, "Buy trusted groceries, organic goods and handmade essentials directly from local sellers.", 14, false);
        copy.setTextColor(Color.parseColor("#DCFCE7"));
        copy.setLineSpacing(Ui.dp(this, 2), 1.0f);
        body.addView(copy);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setPadding(0, Ui.dp(this, 16), 0, 0);
        stats.addView(heroStat("Fresh", "Daily picks"), statParams());
        stats.addView(heroStat("Local", "Fair seller"), statParams());
        stats.addView(heroStat("Fast", "Easy order"), statParams());
        body.addView(stats);

        card.addView(body);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, Ui.dp(this, 16));
        card.setLayoutParams(params);
        return card;
    }

    private LinearLayout.LayoutParams statParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        return p;
    }

    private View heroStat(String title, String label) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#22FFFFFF"));
        bg.setCornerRadius(Ui.dp(this, 16));
        box.setBackground(bg);

        TextView t = Ui.text(this, title, 15, true);
        t.setGravity(Gravity.CENTER);
        t.setTextColor(Color.WHITE);
        TextView l = Ui.text(this, label, 10, false);
        l.setGravity(Gravity.CENTER);
        l.setTextColor(Color.parseColor("#BBF7D0"));
        box.addView(t);
        box.addView(l);
        return box;
    }

    private View categoryRail(LinearLayout products) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, Ui.dp(this, 12));
        String[] categories = {"All", "Vegetables", "Rice & Grains", "Grocery", "Dairy & Eggs", "Organic", "Fruits", "Handmade"};
        for (String category : categories) {
            MaterialButton chip = new MaterialButton(this);
            chip.setText(category);
            chip.setTextSize(12);
            chip.setAllCaps(false);
            chip.setCornerRadius(Ui.dp(this, 18));
            chip.setTextColor(getColor(R.color.green_900));
            chip.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#BEE5C8")));
            chip.setStrokeWidth(Ui.dp(this, 1));
            chip.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            chip.setMinHeight(0);
            chip.setMinimumHeight(0);
            chip.setPadding(Ui.dp(this, 14), Ui.dp(this, 7), Ui.dp(this, 14), Ui.dp(this, 7));
            chip.setOnClickListener(v -> loadProducts(products, "All".equals(category) ? "" : category));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, Ui.dp(this, 40));
            p.setMargins(0, 0, Ui.dp(this, 8), 0);
            row.addView(chip, p);
        }
        scroll.addView(row);
        return scroll;
    }

    private void loadProducts(LinearLayout box, String query) {
        box.removeAllViews();
        box.addView(new ProgressBar(this));

        // Same endpoint used by Angular storefront. If an older database has
        // inconsistent approval values, fall back to getall and filter here.
        api.get("product/public", new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                JSONArray products = parseArray(body);
                if (products.length() == 0) {
                    loadProductsFallback(box, query);
                    return;
                }
                renderProducts(box, products, query);
            }

            @Override
            public void onError(String message) {
                loadProductsFallback(box, query);
            }
        });
    }

    private void loadProductsFallback(LinearLayout box, String query) {
        api.get("product/getall", new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                renderProducts(box, parseArray(body), query);
            }

            @Override
            public void onError(String message) {
                box.removeAllViews();
                if (query == null || query.trim().isEmpty()) {
                    renderProducts(box, demoProducts(), "");
                } else {
                    box.addView(emptyProductsView(query));
                }
            }
        });
    }

    private JSONArray parseArray(String body) {
        try {
            String value = body == null ? "" : body.trim();
            if (value.startsWith("[")) return new JSONArray(value);
            JSONObject wrapper = new JSONObject(value);
            JSONArray data = wrapper.optJSONArray("data");
            if (data == null) data = wrapper.optJSONArray("content");
            if (data == null) data = wrapper.optJSONArray("products");
            return data == null ? new JSONArray() : data;
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }

    private void renderProducts(LinearLayout box, JSONArray array, String query) {
        box.removeAllViews();
        int shown = 0;
        String needle = query == null ? "" : query.trim().toLowerCase();

        for (int i = 0; i < array.length(); i++) {
            JSONObject product = array.optJSONObject(i);
            if (product == null) continue;

            // getall fallback may contain pending/rejected products.
            String approval = product.optString("approvalStatus", "APPROVED");
            if (!approval.isEmpty() && !"APPROVED".equalsIgnoreCase(approval)) continue;

            String name = product.optString("name", "");
            String nameBn = product.optString("nameBn", "");
            String category = product.optString("categoryName", "");
            if (!needle.isEmpty()
                    && !name.toLowerCase().contains(needle)
                    && !nameBn.toLowerCase().contains(needle)
                    && !category.toLowerCase().contains(needle)) continue;

            box.addView(productCard(product));
            shown++;
        }

        if (shown == 0) {
            if (needle.isEmpty() && array != demoProducts()) {
                renderProducts(box, demoProducts(), "");
            } else {
                box.addView(emptyProductsView(query));
            }
        }
    }

    private JSONArray demoProducts() {
        JSONArray items = new JSONArray();
        addDemoProduct(items, 9001, "Organic Tomato (1kg)", "Vegetables", 80, 64, 120, "T");
        addDemoProduct(items, 9002, "Premium Miniket Rice (5kg)", "Rice & Grains", 420, 340, 75, "R");
        addDemoProduct(items, 9003, "Mustard Oil (1L)", "Grocery", 260, 226, 60, "O");
        addDemoProduct(items, 9004, "Country Eggs (12 pcs)", "Dairy & Eggs", 180, 148, 95, "E");
        addDemoProduct(items, 9005, "Natural Honey (500g)", "Organic", 650, 540, 38, "H");
        addDemoProduct(items, 9006, "Fresh Mango (1kg)", "Fruits", 180, 0, 45, "M");
        addDemoProduct(items, 9007, "Green Tea (100g)", "Beverages", 220, 0, 50, "G");
        addDemoProduct(items, 9008, "Handmade Bamboo Basket", "Handmade", 350, 0, 24, "B");
        return items;
    }

    private void addDemoProduct(JSONArray items, int id, String name, String category, double price, double salePrice, int stock, String icon) {
        try {
            JSONObject product = new JSONObject()
                    .put("id", id)
                    .put("name", name)
                    .put("categoryName", category)
                    .put("price", price)
                    .put("salePrice", salePrice)
                    .put("stock", stock)
                    .put("approvalStatus", "APPROVED")
                    .put("isOnSale", salePrice > 0)
                    .put("productIcon", icon);
            items.put(product);
        } catch (Exception ignored) {
        }
    }

    private View emptyProductsView(String query) {
        MaterialCardView card = Ui.card(this);
        card.setRadius(Ui.dp(this, 20));
        card.setCardElevation(Ui.dp(this, 2));
        card.setStrokeColor(Color.parseColor("#D8EBDD"));
        card.setStrokeWidth(Ui.dp(this, 1));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER);
        body.setPadding(Ui.dp(this, 18), Ui.dp(this, 24), Ui.dp(this, 18), Ui.dp(this, 24));

        TextView icon = Ui.text(this, "RM", 18, true);
        icon.setGravity(Gravity.CENTER);
        icon.setTextColor(getColor(R.color.green_700));
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setColor(getColor(R.color.green_100));
        iconBg.setCornerRadius(Ui.dp(this, 18));
        icon.setBackground(iconBg);
        body.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56)));

        TextView title = Ui.text(this,
                query == null || query.trim().isEmpty() ? "Products are waiting for approval" : "No product matched",
                18, true);
        title.setGravity(Gravity.CENTER);
        title.setTextColor(getColor(R.color.green_900));
        title.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
        body.addView(title);

        TextView text = Ui.text(this,
                query == null || query.trim().isEmpty()
                        ? "Approve products from the admin panel to show them here."
                        : "Try a different keyword or browse the latest approved items.",
                14, false);
        text.setGravity(Gravity.CENTER);
        text.setTextColor(getColor(R.color.text_secondary));
        body.addView(text);
        card.addView(body);
        return card;
    }

    private View productMedia(JSONObject o) {
        String image = o.optString("image", o.optString("productImage", "")).trim();
        if (!image.isEmpty()) {
            ImageView img = new ImageView(this);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ImageLoader.load(ApiClient.imageUrl(image), img, R.drawable.rural_mart_logo);
            return img;
        }

        return new ProductArtView(this, o);
    }

    private int[] productColors(String category) {
        String c = category == null ? "" : category.toLowerCase();
        if (c.contains("rice") || c.contains("grain")) return new int[]{Color.parseColor("#F7D36B"), Color.parseColor("#7BA05B")};
        if (c.contains("oil") || c.contains("grocery")) return new int[]{Color.parseColor("#F9C74F"), Color.parseColor("#F9844A")};
        if (c.contains("egg") || c.contains("dairy")) return new int[]{Color.parseColor("#E9C46A"), Color.parseColor("#BC6C25")};
        if (c.contains("honey") || c.contains("organic")) return new int[]{Color.parseColor("#F59E0B"), Color.parseColor("#92400E")};
        if (c.contains("fruit") || c.contains("mango")) return new int[]{Color.parseColor("#F97316"), Color.parseColor("#16A34A")};
        if (c.contains("tea") || c.contains("beverage")) return new int[]{Color.parseColor("#86EFAC"), Color.parseColor("#166534")};
        if (c.contains("hand") || c.contains("basket")) return new int[]{Color.parseColor("#D97706"), Color.parseColor("#7C2D12")};
        return new int[]{Color.parseColor("#16A34A"), Color.parseColor("#065F46")};
    }

    private String productIcon(JSONObject o) {
        String v = o.optString("productIcon", "").trim();
        if (!v.isEmpty()) return v;
        String name = o.optString("name", o.optString("productName", "P")).trim();
        return name.isEmpty() ? "P" : name.substring(0, 1).toUpperCase();
    }

    private String compactProductLabel(JSONObject o) {
        String name = o.optString("name", o.optString("productName", "Product"));
        int end = name.indexOf(" (");
        if (end > 0) name = name.substring(0, end);
        return name;
    }

    private View productCard(JSONObject o) {
        MaterialCardView card = Ui.card(this);
        card.setRadius(Ui.dp(this, 18));
        card.setStrokeColor(Color.parseColor("#DDECDD"));
        card.setStrokeWidth(Ui.dp(this, 1));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View media = productMedia(o);
        media.setOnClickListener(v -> showProductDetail(o));
        row.addView(media, new LinearLayout.LayoutParams(Ui.dp(this, 112), Ui.dp(this, 116)));
        card.setOnClickListener(v -> showProductDetail(o));
        
        LinearLayout info = Ui.vertical(this);
        info.setPadding(Ui.dp(this, 14), 0, 0, 0);
        info.setOnClickListener(v -> showProductDetail(o));
        TextView category = Ui.text(this, o.optString("categoryName", "Local"), 11, true);
        category.setTextColor(getColor(R.color.green_700));
        category.setPadding(Ui.dp(this, 8), Ui.dp(this, 3), Ui.dp(this, 8), Ui.dp(this, 3));
        GradientDrawable categoryBg = new GradientDrawable();
        categoryBg.setColor(getColor(R.color.green_100));
        categoryBg.setCornerRadius(Ui.dp(this, 12));
        category.setBackground(categoryBg);
        info.addView(category, new LinearLayout.LayoutParams(-2, -2));

        TextView name = Ui.text(this, o.optString("name", "Product"), 17, true);
        name.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 2));
        info.addView(name);
        
        double regularPrice = o.optDouble("price", 0);
        double salePrice = o.optDouble("salePrice", 0);
        double price = salePrice > 0 && salePrice < regularPrice ? salePrice : regularPrice;
        TextView pr = Ui.text(this, "BDT " + String.format("%.2f", price), 18, true);
        pr.setTextColor(getColor(R.color.green_700));
        info.addView(pr);
        if (salePrice > 0 && salePrice < regularPrice) {
            TextView old = Ui.text(this, "Was BDT " + String.format("%.2f", regularPrice), 12, false);
            old.setTextColor(getColor(R.color.text_secondary));
            info.addView(old);
        }
        info.addView(Ui.text(this, "Stock: " + o.optInt("stock", 0), 12, false));
        
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton view = Ui.button(this, "View");
        MaterialButton add = Ui.button(this, "Add");
        MaterialButton save = Ui.button(this, "Save");
        MaterialButton buy = Ui.button(this, "Buy");
        compactProductAction(view);
        compactProductAction(add);
        compactProductAction(save);
        compactProductAction(buy);
        view.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#166534")));
        styleSaveButton(save, isSaved(o));
        buy.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
        actions.addView(view, productActionParams(0, 4));
        actions.addView(add, productActionParams(1, 4));
        actions.addView(save, productActionParams(2, 4));
        actions.addView(buy, productActionParams(3, 4));
        info.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        view.setOnClickListener(v -> showProductDetail(o));
        add.setOnClickListener(v -> {
            try {
                boolean added = cart.add(o);
                Ui.toast(this, added ? "Added to cart" : "Could not add this product");
            } catch (Exception ex) {
                Ui.toast(this, "Could not add this product");
            }
        });
        save.setOnClickListener(v -> toggleWishlist(o, save));
        buy.setOnClickListener(v -> {
            if (cart.add(o)) {
                showCheckout();
            } else {
                Ui.toast(this, "Could not prepare checkout");
            }
        });
        
        row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(row);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, 0, 0, Ui.dp(this, 12));
        card.setLayoutParams(cp);
        return card;
    }

    private void showProductDetail(JSONObject product) {
        LinearLayout body = Ui.vertical(this);
        body.addView(productMedia(product), new LinearLayout.LayoutParams(-1, Ui.dp(this, 180)));
        TextView name = Ui.text(this, product.optString("name", "Product"), 22, true);
        name.setTextColor(getColor(R.color.green_900));
        body.addView(name);
        body.addView(Ui.text(this, product.optString("categoryName", "Local product"), 13, true));
        double regular = product.optDouble("price", 0);
        double sale = product.optDouble("salePrice", 0);
        double price = sale > 0 && sale < regular ? sale : regular;
        TextView pr = Ui.text(this, "BDT " + String.format("%.2f", price), 20, true);
        pr.setTextColor(getColor(R.color.green_700));
        body.addView(pr);
        body.addView(Ui.text(this, "Stock: " + product.optInt("stock", 0), 14, false));
        addIf(body, "Description", product.optString("description"));
        addIf(body, "Origin", product.optString("originArea"));
        addIf(body, "Artisan Story", product.optString("artisanStory"));
        addIf(body, "Craft Process", product.optString("craftProcess"));

        LinearLayout reviews = Ui.vertical(this);
        reviews.setPadding(0, Ui.dp(this, 8), 0, 0);
        reviews.addView(Ui.text(this, "Reviews loading...", 14, false));
        body.addView(reviews);
        loadProductReviews(product.optLong("id", 0), reviews);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton add = Ui.button(this, "Add");
        MaterialButton save = Ui.button(this, "Save");
        MaterialButton review = Ui.button(this, "Review");
        compactProductAction(add);
        compactProductAction(save);
        compactProductAction(review);
        styleSaveButton(save, isSaved(product));
        actions.addView(add, new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1));
        actions.addView(save, new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1));
        actions.addView(review, new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1));
        body.addView(actions);
        add.setOnClickListener(v -> { cart.add(product); Ui.toast(this, "Added to cart"); });
        save.setOnClickListener(v -> toggleWishlist(product, save));
        review.setOnClickListener(v -> reviewDialog(product));

        new AlertDialog.Builder(this).setTitle("Product Details").setView(Ui.scroll(this, body)).setPositiveButton("Close", null).show();
    }

    private void addIf(LinearLayout body, String label, String value) {
        if (value == null || value.trim().isEmpty()) return;
        body.addView(Ui.text(this, label, 15, true));
        body.addView(Ui.text(this, value.trim(), 14, false));
    }

    private void loadProductReviews(long productId, LinearLayout box) {
        if (productId <= 0) return;
        api.get("products/reviews/product/" + productId + "/stats", new ApiClient.Callback() {
            public void onSuccess(String s) {
                try {
                    JSONObject stats = new JSONObject(s);
                    box.removeAllViews();
                    box.addView(Ui.text(MainActivity.this, "Rating: " + stats.optDouble("averageRating", 0) + " / 5 (" + stats.optInt("totalReviews", 0) + " reviews)", 14, true));
                } catch (Exception ignored) {
                    box.removeAllViews();
                }
            }
            public void onError(String m) {
                box.removeAllViews();
            }
        });
    }

    private void reviewDialog(JSONObject product) {
        LinearLayout f = Ui.vertical(this);
        Spinner rating = new Spinner(this);
        rating.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"5", "4", "3", "2", "1"}));
        f.addView(rating);
        TextInputEditText comment = Ui.input(this, f, "Review comment", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        new AlertDialog.Builder(this).setTitle("Write Review").setView(f).setNegativeButton("Cancel", null).setPositiveButton("Submit", (d, w) -> {
            try {
                JSONObject body = new JSONObject()
                        .put("customerId", session.userId())
                        .put("productId", product.optLong("id", 0))
                        .put("rating", Integer.parseInt(String.valueOf(rating.getSelectedItem())))
                        .put("comment", String.valueOf(comment.getText()).trim());
                api.post("products/reviews", body, new ApiClient.Callback() {
                    public void onSuccess(String s) { Ui.toast(MainActivity.this, "Review submitted"); }
                    public void onError(String m) { Ui.toast(MainActivity.this, m); }
                });
            } catch (Exception e) {
                Ui.toast(this, "Could not submit review");
            }
        }).show();
    }

    private void toggleWishlist(JSONObject product) {
        toggleWishlist(product, null);
    }

    private void toggleWishlist(JSONObject product, MaterialButton button) {
        long userId = session.userId();
        long productId = product.optLong("id", product.optLong("productId", 0));
        if (userId <= 0 || productId <= 0) {
            Ui.toast(this, "Sign in and choose a valid product");
            return;
        }
        if (button != null) button.setEnabled(false);
        api.get("wishlist/user/" + userId + "/product/" + productId + "/exists", new ApiClient.Callback() {
            public void onSuccess(String s) {
                boolean exists = false;
                try { exists = new JSONObject(s).optBoolean("exists"); } catch (Exception ignored) {}
                if (exists) {
                    api.delete("wishlist/user/" + userId + "/product/" + productId, new ApiClient.Callback() {
                        public void onSuccess(String b) {
                            savedProductIds.remove(productId);
                            if (button != null) {
                                button.setEnabled(true);
                                styleSaveButton(button, false);
                            }
                            Ui.toast(MainActivity.this, "Removed from wishlist");
                        }
                        public void onError(String m) {
                            if (button != null) button.setEnabled(true);
                            Ui.toast(MainActivity.this, m);
                        }
                    });
                } else {
                    api.post("wishlist/user/" + userId + "/product/" + productId, new JSONObject(), new ApiClient.Callback() {
                        public void onSuccess(String b) {
                            savedProductIds.add(productId);
                            if (button != null) {
                                button.setEnabled(true);
                                styleSaveButton(button, true);
                            }
                            Ui.toast(MainActivity.this, "Saved to wishlist");
                        }
                        public void onError(String m) {
                            if (button != null) button.setEnabled(true);
                            Ui.toast(MainActivity.this, m);
                        }
                    });
                }
            }
            public void onError(String m) {
                if (button != null) button.setEnabled(true);
                Ui.toast(MainActivity.this, m);
            }
        });
    }

    private void loadWishlistState() {
        loadWishlistState(null);
    }

    private void loadWishlistState(Runnable after) {
        long userId = session.userId();
        if (userId <= 0) {
            savedProductIds.clear();
            if (after != null) after.run();
            return;
        }
        api.get("wishlist/user/" + userId, new ApiClient.Callback() {
            public void onSuccess(String s) {
                savedProductIds.clear();
                JSONArray items = parseArray(s);
                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.optJSONObject(i);
                    if (item == null) continue;
                    JSONObject product = item.optJSONObject("product");
                    long productId = product != null ? product.optLong("id", 0) : item.optLong("productId", 0);
                    if (productId > 0) savedProductIds.add(productId);
                }
                if (after != null) after.run();
            }
            public void onError(String m) {
                savedProductIds.clear();
                if (after != null) after.run();
            }
        });
    }

    private boolean isSaved(JSONObject product) {
        return product != null && savedProductIds.contains(product.optLong("id", product.optLong("productId", 0)));
    }

    private void styleSaveButton(MaterialButton button, boolean saved) {
        button.setText(saved ? "Saved" : "Save");
        button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(saved ? "#065F46" : "#0F766E")));
    }

    private void compactProductAction(MaterialButton button) {
        button.setAllCaps(false);
        button.setTextSize(10);
        button.setSingleLine(true);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setPadding(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        button.setGravity(Gravity.CENTER);
    }

    private LinearLayout.LayoutParams productActionParams(int index, int count) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 42), 1);
        int gap = Ui.dp(this, 2);
        p.setMargins(index == 0 ? 0 : gap, Ui.dp(this, 6), index == count - 1 ? 0 : gap, 0);
        return p;
    }

    private void showCart() {
        toolbar.setTitle("Shopping Cart");
        LinearLayout root = Ui.vertical(this);
        JSONArray a = cart.items();
        if (a.length() == 0) {
            root.addView(Ui.text(this, "Your cart is empty.", 18, true));
            set(root);
            return;
        }
        for (int i = 0; i < a.length(); i++) {
            final int idx = i;
            JSONObject x = a.optJSONObject(i);
            MaterialCardView c = Ui.card(this);
            LinearLayout l = Ui.vertical(this);
            l.setPadding(0, 0, 0, 0);
            l.addView(Ui.text(this, x.optString("productName"), 17, true));
            l.addView(Ui.text(this, "BDT " + x.optDouble("unitPrice") + " x " + x.optInt("quantity", 1), 15, false));
            MaterialButton rm = Ui.button(this, "Remove");
            rm.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getColor(R.color.danger)));
            l.addView(rm);
            rm.setOnClickListener(v -> {
                cart.remove(idx);
                showCart();
            });
            c.addView(l);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, 0, 0, 10);
            root.addView(c, p);
        }
        TextView total = Ui.text(this, "Total: BDT " + String.format("%.2f", cart.subtotal()), 22, true);
        total.setTextColor(getColor(R.color.green_700));
        root.addView(total);
        MaterialButton checkout = Ui.button(this, "Proceed to Checkout");
        root.addView(checkout);
        checkout.setOnClickListener(v -> showCheckout());
        set(Ui.scroll(this, root));
    }

    private void showWishlist() {
        toolbar.setTitle("Wishlist");
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, "Saved Products", 24, true));
        LinearLayout list = Ui.vertical(this);
        list.addView(new ProgressBar(this));
        root.addView(list);
        set(Ui.scroll(this, root));
        long userId = session.userId();
        api.get("wishlist/user/" + userId, new ApiClient.Callback() {
            public void onSuccess(String s) {
                list.removeAllViews();
                try {
                    JSONArray items = new JSONArray(s);
                    if (items.length() == 0) list.addView(Ui.text(MainActivity.this, "No saved products yet.", 16, false));
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject row = items.optJSONObject(i);
                        JSONObject product = row == null ? null : row.optJSONObject("product");
                        if (product == null) continue;
                        MaterialCardView card = Ui.card(MainActivity.this);
                        LinearLayout body = new LinearLayout(MainActivity.this);
                        body.setOrientation(LinearLayout.HORIZONTAL);
                        body.addView(productMedia(product), new LinearLayout.LayoutParams(Ui.dp(MainActivity.this, 86), Ui.dp(MainActivity.this, 86)));
                        LinearLayout info = Ui.vertical(MainActivity.this);
                        info.setPadding(Ui.dp(MainActivity.this, 12), 0, 0, 0);
                        info.addView(Ui.text(MainActivity.this, product.optString("name", "Product"), 17, true));
                        info.addView(Ui.text(MainActivity.this, "BDT " + product.optDouble("price"), 14, false));
                        MaterialButton remove = Ui.button(MainActivity.this, "Remove");
                        info.addView(remove);
                        long productId = product.optLong("id");
                        remove.setOnClickListener(v -> api.delete("wishlist/user/" + userId + "/product/" + productId, new ApiClient.Callback() {
                            public void onSuccess(String b) { Ui.toast(MainActivity.this, "Removed"); showWishlist(); }
                            public void onError(String m) { Ui.toast(MainActivity.this, m); }
                        }));
                        body.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
                        card.addView(body);
                        list.addView(card);
                    }
                } catch (Exception e) {
                    list.addView(Ui.text(MainActivity.this, "Could not read wishlist.", 15, false));
                }
            }
            public void onError(String m) {
                list.removeAllViews();
                list.addView(Ui.text(MainActivity.this, m, 15, false));
            }
        });
    }

    private void showCheckout() {
        toolbar.setTitle("Checkout");
        JSONArray items = cart.items();
        if (items.length() == 0) {
            showCart();
            Ui.toast(this, "Your cart is empty");
            return;
        }

        LinearLayout root = Ui.vertical(this);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 24));

        MaterialCardView formCard = Ui.card(this);
        formCard.setRadius(Ui.dp(this, 18));
        LinearLayout f = Ui.vertical(this);
        f.setPadding(0, 0, 0, 0);
        TextView title = Ui.text(this, "Shipping Details", 22, true);
        title.setTextColor(getColor(R.color.green_900));
        f.addView(title);

        JSONObject u = session.user();
        TextInputEditText name = Ui.input(this, f, "Customer name", InputType.TYPE_CLASS_TEXT);
        name.setText(u.optString("name"));
        TextInputEditText phone = Ui.input(this, f, "Phone", InputType.TYPE_CLASS_PHONE);
        phone.setText(u.optString("phone"));
        TextInputEditText address = Ui.input(this, f, "Shipping address", InputType.TYPE_CLASS_TEXT);
        address.setText(u.optString("address"));
        TextInputEditText note = Ui.input(this, f, "Order note (optional)", InputType.TYPE_CLASS_TEXT);

        f.addView(Ui.text(this, "Payment Method", 14, true));
        Spinner pay = new Spinner(this);
        pay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Cash on Delivery", "bKash", "Nagad"}));
        f.addView(pay);

        TextView couponTitle = Ui.text(this, "Have a Coupon?", 16, true);
        couponTitle.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 2));
        f.addView(couponTitle);
        LinearLayout couponRow = new LinearLayout(this);
        couponRow.setOrientation(LinearLayout.HORIZONTAL);
        TextInputEditText coupon = new TextInputEditText(this);
        coupon.setHint("Enter coupon code");
        coupon.setSingleLine(true);
        couponRow.addView(coupon, new LinearLayout.LayoutParams(0, -2, 1));
        MaterialButton applyCoupon = Ui.button(this, "Apply");
        couponRow.addView(applyCoupon, new LinearLayout.LayoutParams(Ui.dp(this, 96), -2));
        f.addView(couponRow);
        TextView couponMsg = Ui.text(this, "", 13, false);
        f.addView(couponMsg);
        formCard.addView(f);
        root.addView(formCard);

        MaterialCardView summaryCard = Ui.card(this);
        LinearLayout summary = Ui.vertical(this);
        summary.setPadding(0, 0, 0, 0);
        summaryCard.addView(summary);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        root.addView(summaryCard, sp);

        final double[] discount = {0};
        final long[] couponId = {0};
        final String[] couponCode = {""};
        Runnable renderSummary = () -> renderCheckoutSummary(summary, cart.items(), discount[0]);
        renderSummary.run();

        applyCoupon.setOnClickListener(v -> {
            String code = String.valueOf(coupon.getText()).trim().toUpperCase();
            if (code.isEmpty()) return;
            applyCoupon.setEnabled(false);
            couponMsg.setText("Checking coupon...");
            JSONObject body = new JSONObject();
            try {
                body.put("code", code);
                body.put("orderTotal", cart.subtotal());
            } catch (Exception ignored) {
            }
            api.post("coupon/validate", body, new ApiClient.Callback() {
                public void onSuccess(String s) {
                    applyCoupon.setEnabled(true);
                    try {
                        JSONObject r = new JSONObject(s);
                        if (r.optBoolean("valid")) {
                            discount[0] = r.optDouble("discountAmount", 0);
                            couponId[0] = r.optLong("couponId", 0);
                            couponCode[0] = code;
                            couponMsg.setText(r.optString("message", code + " applied"));
                            couponMsg.setTextColor(getColor(R.color.green_700));
                            renderSummary.run();
                        } else {
                            discount[0] = 0;
                            couponId[0] = 0;
                            couponCode[0] = "";
                            couponMsg.setText(r.optString("message", "Invalid coupon"));
                            couponMsg.setTextColor(getColor(R.color.danger));
                            renderSummary.run();
                        }
                    } catch (Exception e) {
                        couponMsg.setText("Invalid coupon response");
                        couponMsg.setTextColor(getColor(R.color.danger));
                    }
                }
                public void onError(String m) {
                    applyCoupon.setEnabled(true);
                    couponMsg.setText(m);
                    couponMsg.setTextColor(getColor(R.color.danger));
                }
            });
        });

        MaterialButton place = Ui.button(this, "Place Order - BDT " + String.format("%.2f", cart.subtotal()));
        root.addView(place);
        place.setOnClickListener(v -> {
            String method = paymentValue(String.valueOf(pay.getSelectedItem()));
            placeOrder(name, phone, address, note, method, discount[0], couponCode[0], couponId[0], place);
        });

        set(Ui.scroll(this, root));
    }

    private void renderCheckoutSummary(LinearLayout summary, JSONArray items, double discount) {
        summary.removeAllViews();
        TextView title = Ui.text(this, "Order Summary", 22, true);
        title.setTextColor(getColor(R.color.green_900));
        summary.addView(title);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            double line = item.optDouble("unitPrice") * item.optInt("quantity", 1);
            summary.addView(Ui.text(this, item.optString("productName") + " x" + item.optInt("quantity", 1) + "  BDT " + String.format("%.2f", line), 14, false));
        }
        double subtotal = cart.subtotal();
        double total = Math.max(0, subtotal - discount);
        summary.addView(Ui.text(this, "Subtotal: BDT " + String.format("%.2f", subtotal), 15, false));
        summary.addView(Ui.text(this, "Shipping: FREE", 15, true));
        if (discount > 0) {
            TextView d = Ui.text(this, "Coupon Discount: - BDT " + String.format("%.2f", discount), 15, true);
            d.setTextColor(getColor(R.color.green_700));
            summary.addView(d);
        }
        TextView totalText = Ui.text(this, "Total: BDT " + String.format("%.2f", total), 20, true);
        totalText.setTextColor(getColor(R.color.green_700));
        summary.addView(totalText);
    }

    private String paymentValue(String label) {
        String value = label == null ? "" : label.toLowerCase();
        if (value.contains("bkash")) return "bkash";
        if (value.contains("nagad")) return "nagad";
        return "cod";
    }

    private void placeOrder(TextInputEditText name, TextInputEditText phone, TextInputEditText address, TextInputEditText note, String pay, double discount, String couponCode, long couponId, MaterialButton placeButton) {
        try {
            String customerName = String.valueOf(name.getText()).trim();
            String customerPhone = String.valueOf(phone.getText()).trim();
            String shippingAddress = String.valueOf(address.getText()).trim();
            if (customerName.isEmpty() || customerPhone.isEmpty() || shippingAddress.isEmpty()) {
                Ui.toast(this, "Please fill in all required shipping details");
                return;
            }

            JSONArray items = cart.items();
            if (items.length() == 0) {
                Ui.toast(this, "Your cart is empty");
                return;
            }
            for (int i = 0; i < items.length(); i++) {
                JSONObject x = items.getJSONObject(i);
                x.put("totalPrice", x.optDouble("unitPrice") * x.optInt("quantity", 1));
            }
            double subtotal = cart.subtotal();
            double total = Math.max(0, subtotal - discount);
            JSONObject u = session.user();
            JSONObject o = new JSONObject().put("customerName", customerName).put("customerPhone", customerPhone).put("customerEmail", u.optString("email")).put("shippingAddress", shippingAddress).put("paymentMethod", pay).put("paymentStatus", "cod".equals(pay) ? "COD_PENDING" : "PENDING").put("orderNote", String.valueOf(note.getText()).trim()).put("discountAmount", discount).put("couponCode", couponCode == null || couponCode.isEmpty() ? JSONObject.NULL : couponCode).put("subtotal", subtotal).put("totalAmount", total).put("items", items);
            placeButton.setEnabled(false);
            placeButton.setText(("cod".equals(pay) ? "Placing order..." : "Placing order & preparing payment..."));
            api.post("order/place", o, new ApiClient.Callback() {
                public void onSuccess(String s) {
                    if (couponId > 0) api.post("coupon/mark-used/" + couponId, new JSONObject(), new ApiClient.Callback() { public void onSuccess(String b) {} public void onError(String m) {} });
                    try {
                        JSONObject r = new JSONObject(s);
                        String code = r.optString("orderCode", "");
                        cart.clear();
                        if (!"cod".equals(pay) && !code.isEmpty()) {
                            startOnlinePayment(code);
                        }
                        showCheckoutSuccess(code);
                    } catch (Exception e) {
                        cart.clear();
                        showCheckoutSuccess("");
                    }
                }
                public void onError(String m) {
                    placeButton.setEnabled(true);
                    placeButton.setText("Place Order - BDT " + String.format("%.2f", Math.max(0, cart.subtotal() - discount)));
                    Ui.toast(MainActivity.this, m);
                }
            });
        } catch (Exception e) {
            Ui.toast(this, "Could not prepare order");
        }
    }

    private void startOnlinePayment(String orderCode) {
        JSONObject body = new JSONObject();
        try {
            body.put("orderCode", orderCode);
        } catch (Exception ignored) {
        }
        api.post("payment/initiate", body, new ApiClient.Callback() {
            public void onSuccess(String s) {
                try {
                    JSONObject r = new JSONObject(s);
                    String url = r.optString("gatewayUrl", "");
                    if (r.optBoolean("success") && !url.isEmpty()) {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } else {
                        Ui.toast(MainActivity.this, r.optString("message", "Online payment unavailable. You can pay on delivery."));
                    }
                } catch (Exception e) {
                    Ui.toast(MainActivity.this, "Online payment unavailable. Your order is saved.");
                }
            }
            public void onError(String m) {
                Ui.toast(MainActivity.this, "Online payment unavailable. Your order is saved.");
            }
        });
    }

    private void showCheckoutSuccess(String code) {
        toolbar.setTitle("Order Placed");
        LinearLayout root = Ui.vertical(this);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = Ui.text(this, "Order placed successfully", 24, true);
        title.setTextColor(getColor(R.color.green_900));
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        String message = code == null || code.isEmpty()
                ? "Your order has been submitted."
                : "Your order code is " + code + ".";
        TextView body = Ui.text(this, message, 16, false);
        body.setGravity(Gravity.CENTER);
        root.addView(body);
        MaterialButton track = Ui.button(this, "Track Order");
        root.addView(track);
        track.setOnClickListener(v -> showOrders(code));
        MaterialButton home = Ui.button(this, "Continue Shopping");
        root.addView(home);
        home.setOnClickListener(v -> showHome());
        set(root);
    }

    private void showOrders() {
        showOrders("");
    }

    private void showOrders(String initialCode) {
        toolbar.setTitle("Track My Order");
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, "Enter your order code to see status and return options.", 16, false));
        TextInputEditText code = Ui.input(this, root, "Order code (e.g. RURAL-20260711-1234)", InputType.TYPE_CLASS_TEXT);
        if (initialCode != null) code.setText(initialCode);
        MaterialButton track = Ui.button(this, "Track Order");
        root.addView(track);
        LinearLayout result = Ui.vertical(this);
        result.setPadding(0, 20, 0, 0);
        root.addView(result);
        track.setOnClickListener(v -> {
            String c = String.valueOf(code.getText()).trim().replace(" ", "").toUpperCase();
            if (c.isEmpty()) {
                Ui.toast(this, "Enter order code");
                return;
            }
            result.removeAllViews();
            result.addView(new ProgressBar(this));
            api.get("order/code/" + Uri.encode(c), new ApiClient.Callback() {
                public void onSuccess(String s) {
                    result.removeAllViews();
                    try {
                        JSONObject o = new JSONObject(s);
                        result.addView(orderCard(o));
                    } catch (Exception e) {
                        result.addView(Ui.text(MainActivity.this, "Invalid response", 15, false));
                    }
                }
                public void onError(String m) {
                    result.removeAllViews();
                    result.addView(Ui.text(MainActivity.this, m, 15, false));
                }
            });
        });
        set(Ui.scroll(this, root));
        if (initialCode != null && !initialCode.trim().isEmpty()) {
            track.performClick();
        }
    }

    private View orderCard(JSONObject o) {
        MaterialCardView c = Ui.card(this);
        LinearLayout l = Ui.vertical(this);
        l.setPadding(0, 0, 0, 0);
        l.addView(Ui.text(this, o.optString("orderCode", "Order"), 20, true));
        l.addView(Ui.text(this, "Status: " + o.optString("status", "PENDING"), 16, true));
        l.addView(Ui.text(this, "Payment: " + o.optString("paymentStatus", "PENDING"), 15, false));
        l.addView(Ui.text(this, "Total: BDT " + o.optDouble("totalAmount"), 17, true));
        JSONArray items = o.optJSONArray("items");
        if (items != null) for (int i = 0; i < items.length(); i++) {
            JSONObject x = items.optJSONObject(i);
            l.addView(Ui.text(this, "- " + x.optString("productName") + " x " + x.optInt("quantity", 1), 14, false));
        }
        if ("DELIVERED".equalsIgnoreCase(o.optString("status")) && items != null && items.length() > 0) {
            MaterialButton ret = Ui.button(this, "Request Return");
            l.addView(ret);
            ret.setOnClickListener(v -> returnDialog(o, items.optJSONObject(0)));
        }
        c.addView(l);
        return c;
    }

    private void returnDialog(JSONObject order, JSONObject item) {
        LinearLayout f = Ui.vertical(this);
        TextInputEditText reason = Ui.input(this, f, "Return reason", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        f.addView(Ui.text(this, "Refund Details", 16, true));
        Spinner method = new Spinner(this);
        String payment = order.optString("paymentMethod", "").toUpperCase();
        String[] methods = "COD".equals(payment)
                ? new String[]{"bKash", "Nagad", "Rocket", "Bank transfer", "Rural Mart wallet"}
                : new String[]{"Original payment method", "bKash", "Nagad", "Rocket", "Bank transfer", "Rural Mart wallet"};
        method.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, methods));
        f.addView(method);
        TextInputEditText acc = Ui.input(this, f, "Account number", InputType.TYPE_CLASS_TEXT);
        acc.setHint("01XXXXXXXXX or bank account");
        TextInputEditText accName = Ui.input(this, f, "Account holder name", InputType.TYPE_CLASS_TEXT);
        accName.setText(order.optString("customerName", ""));
        TextInputEditText bank = Ui.input(this, f, "Bank name", InputType.TYPE_CLASS_TEXT);
        TextInputEditText branch = Ui.input(this, f, "Branch", InputType.TYPE_CLASS_TEXT);
        TextView note = Ui.text(this, "The admin will refund only to these customer-provided details.", 12, false);
        note.setTextColor(getColor(R.color.text_secondary));
        f.addView(note);
        Runnable updateRefundFields = () -> {
            String selected = refundMethodValue(String.valueOf(method.getSelectedItem()));
            boolean needsAccount = !"ORIGINAL_PAYMENT".equals(selected);
            boolean bankSelected = "BANK".equals(selected);
            acc.setVisibility(needsAccount ? View.VISIBLE : View.GONE);
            accName.setVisibility(needsAccount ? View.VISIBLE : View.GONE);
            bank.setVisibility(bankSelected ? View.VISIBLE : View.GONE);
            branch.setVisibility(bankSelected ? View.VISIBLE : View.GONE);
        };
        method.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateRefundFields.run();
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                updateRefundFields.run();
            }
        });
        updateRefundFields.run();
        new AlertDialog.Builder(this).setTitle("Return & Refund").setView(f).setNegativeButton("Cancel", null).setPositiveButton("Submit", (d, w) -> {
            try {
                String refundMethod = refundMethodValue(String.valueOf(method.getSelectedItem()));
                String accountNumber = String.valueOf(acc.getText()).trim();
                String accountName = String.valueOf(accName.getText()).trim();
                String bankName = String.valueOf(bank.getText()).trim();
                if (String.valueOf(reason.getText()).trim().isEmpty()) {
                    Ui.toast(this, "Return reason is required");
                    return;
                }
                if (!"ORIGINAL_PAYMENT".equals(refundMethod) && (accountNumber.isEmpty() || accountName.isEmpty())) {
                    Ui.toast(this, "Account number and holder name are required");
                    return;
                }
                if ("BANK".equals(refundMethod) && bankName.isEmpty()) {
                    Ui.toast(this, "Bank name is required");
                    return;
                }
                JSONObject b = new JSONObject().put("orderId", order.optLong("id")).put("productName", item.optString("productName")).put("reason", String.valueOf(reason.getText()).trim()).put("refundMethod", refundMethod).put("refundAccountNumber", accountNumber).put("refundAccountName", accountName).put("refundBankName", bankName).put("refundBranch", String.valueOf(branch.getText()).trim());
                api.post("order/return/request", b, new ApiClient.Callback() {
                    public void onSuccess(String s) {
                        Ui.toast(MainActivity.this, "Return request submitted");
                    }
                    public void onError(String m) {
                        Ui.toast(MainActivity.this, m);
                    }
                });
            } catch (Exception ignored) {
            }
        }).show();
    }

    private String refundMethodValue(String label) {
        String v = label == null ? "" : label.toLowerCase();
        if (v.contains("original")) return "ORIGINAL_PAYMENT";
        if (v.contains("bkash")) return "BKASH";
        if (v.contains("nagad")) return "NAGAD";
        if (v.contains("rocket")) return "ROCKET";
        if (v.contains("bank")) return "BANK";
        if (v.contains("wallet")) return "WALLET";
        return "";
    }

    private void showAccount() {
        toolbar.setTitle("My Account");
        LinearLayout root = Ui.vertical(this);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 28));
        JSONObject u = session.user();

        MaterialCardView profileCard = new MaterialCardView(this);
        profileCard.setRadius(Ui.dp(this, 24));
        profileCard.setCardElevation(Ui.dp(this, 8));
        profileCard.setStrokeWidth(0);
        LinearLayout profile = new LinearLayout(this);
        profile.setOrientation(LinearLayout.VERTICAL);
        profile.setGravity(Gravity.CENTER_HORIZONTAL);
        profile.setPadding(Ui.dp(this, 22), Ui.dp(this, 28), Ui.dp(this, 22), Ui.dp(this, 24));
        GradientDrawable profileBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#064E2B"), Color.parseColor("#118447")});
        profileBg.setCornerRadius(Ui.dp(this, 24));
        profile.setBackground(profileBg);

        profile.addView(accountAvatar(u), new LinearLayout.LayoutParams(Ui.dp(this, 120), Ui.dp(this, 120)));
        TextView name = Ui.text(this, u.optString("name", "Customer"), 24, true);
        name.setTextColor(Color.WHITE);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, Ui.dp(this, 14), 0, 0);
        profile.addView(name);
        TextView role = Ui.text(this, session.role() + " account", 13, true);
        role.setTextColor(Color.parseColor("#BBF7D0"));
        role.setGravity(Gravity.CENTER);
        profile.addView(role);
        if (!u.optString("userCode", "").isEmpty()) {
            TextView code = Ui.text(this, u.optString("userCode"), 12, false);
            code.setTextColor(Color.parseColor("#DCFCE7"));
            code.setGravity(Gravity.CENTER);
            profile.addView(code);
        }
        profileCard.addView(profile);
        root.addView(profileCard);

        MaterialCardView settingsCard = Ui.card(this);
        settingsCard.setRadius(Ui.dp(this, 20));
        LinearLayout settings = Ui.vertical(this);
        settings.setPadding(Ui.dp(this, 4), Ui.dp(this, 2), Ui.dp(this, 4), Ui.dp(this, 4));
        TextView eyebrow = Ui.text(this, "ACCOUNT", 11, true);
        eyebrow.setTextColor(getColor(R.color.green_700));
        settings.addView(eyebrow);
        TextView title = Ui.text(this, "Profile Settings", 22, true);
        title.setTextColor(getColor(R.color.green_900));
        settings.addView(title);
        settings.addView(profileField("Name", u.optString("name", "Customer")));
        settings.addView(profileField("Email", u.optString("email", "Not added")));
        settings.addView(profileField("Phone", u.optString("phone", "Not added")));
        settings.addView(profileField("Address", u.optString("address", "Not added")));
        TextInputEditText editName = Ui.input(this, settings, "Name", InputType.TYPE_CLASS_TEXT);
        editName.setText(u.optString("name", ""));
        TextInputEditText editEmail = Ui.input(this, settings, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        editEmail.setText(u.optString("email", ""));
        TextInputEditText editPhone = Ui.input(this, settings, "Phone", InputType.TYPE_CLASS_PHONE);
        editPhone.setText(u.optString("phone", ""));
        TextInputEditText editAddress = Ui.input(this, settings, "Address", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editAddress.setText(u.optString("address", ""));
        TextInputEditText newPassword = Ui.input(this, settings, "New Password (leave blank to keep current)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        TextInputEditText confirmPassword = Ui.input(this, settings, "Confirm New Password", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        MaterialButton saveProfile = Ui.button(this, "Save Profile");
        LinearLayout.LayoutParams saveProfileParams = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        saveProfileParams.setMargins(0, Ui.dp(this, 8), 0, 0);
        settings.addView(saveProfile, saveProfileParams);
        saveProfile.setOnClickListener(v -> saveProfile(editName, editEmail, editPhone, editAddress, newPassword, confirmPassword, saveProfile));
        settingsCard.addView(settings);
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(-1, -2);
        settingsParams.setMargins(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        root.addView(settingsCard, settingsParams);

        MaterialCardView actionsCard = Ui.card(this);
        actionsCard.setRadius(Ui.dp(this, 20));
        LinearLayout actions = Ui.vertical(this);
        actions.setPadding(Ui.dp(this, 4), Ui.dp(this, 2), Ui.dp(this, 4), Ui.dp(this, 6));
        TextView quickTitle = Ui.text(this, "Quick Actions", 18, true);
        quickTitle.setTextColor(getColor(R.color.green_900));
        actions.addView(quickTitle);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton orders = profileActionButton("My Orders");
        MaterialButton wishlist = profileActionButton("Wishlist");
        MaterialButton cartBtn = profileActionButton("Cart");
        row1.addView(orders, actionGridParams(0, 3));
        row1.addView(wishlist, actionGridParams(1, 3));
        row1.addView(cartBtn, actionGridParams(2, 3));
        actions.addView(row1);
        orders.setOnClickListener(v -> showOrders());
        wishlist.setOnClickListener(v -> showWishlist());
        cartBtn.setOnClickListener(v -> showCart());

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton refresh = profileActionButton("Refresh");
        MaterialButton seller = profileActionButton(session.isSeller() ? "Open Seller Center" : "Become a Seller");
        seller.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
        row2.addView(refresh, actionGridParams(0, 2));
        row2.addView(seller, actionGridParams(1, 2));
        actions.addView(row2);
        refresh.setOnClickListener(v -> refreshProfile());
        seller.setOnClickListener(v -> openSeller());
        actionsCard.addView(actions);
        root.addView(actionsCard);

        MaterialButton logout = Ui.button(this, "Logout");
        logout.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.danger)));
        LinearLayout.LayoutParams logoutParams = new LinearLayout.LayoutParams(-1, Ui.dp(this, 48));
        logoutParams.setMargins(0, Ui.dp(this, 14), 0, 0);
        root.addView(logout, logoutParams);
        logout.setOnClickListener(v -> {
            session.clear();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });
        set(Ui.scroll(this, root));
    }

    private void showSellerApply() {
        toolbar.setTitle("Become a Seller");
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, "Start selling rural products", 25, true));
        TextInputEditText name = Ui.input(this, root, "Seller name", InputType.TYPE_CLASS_TEXT);
        name.setText(session.user().optString("name"));
        TextInputEditText shop = Ui.input(this, root, "Shop name", InputType.TYPE_CLASS_TEXT);
        TextInputEditText nid = Ui.input(this, root, "NID number", InputType.TYPE_CLASS_NUMBER);
        TextInputEditText phone = Ui.input(this, root, "Phone", InputType.TYPE_CLASS_PHONE);
        phone.setText(session.user().optString("phone"));
        TextInputEditText address = Ui.input(this, root, "Business address", InputType.TYPE_CLASS_TEXT);
        TextInputEditText district = Ui.input(this, root, "District", InputType.TYPE_CLASS_TEXT);
        TextInputEditText category = Ui.input(this, root, "Product category", InputType.TYPE_CLASS_TEXT);
        Spinner pay = new Spinner(this);
        pay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"bKash", "Nagad", "Bank"}));
        root.addView(pay);
        TextInputEditText payNo = Ui.input(this, root, "Payment account number", InputType.TYPE_CLASS_PHONE);
        MaterialButton apply = Ui.button(this, "Submit Seller Application");
        root.addView(apply);
        apply.setOnClickListener(v -> {
            try {
                JSONObject b = new JSONObject().put("name", String.valueOf(name.getText())).put("shopName", String.valueOf(shop.getText())).put("nidNo", String.valueOf(nid.getText())).put("phone", String.valueOf(phone.getText())).put("email", session.user().optString("email")).put("address", String.valueOf(address.getText())).put("district", String.valueOf(district.getText())).put("productCategory", String.valueOf(category.getText())).put("paymentMethod", String.valueOf(pay.getSelectedItem())).put("paymentNumber", String.valueOf(payNo.getText())).put("user", new JSONObject().put("id", session.userId()));
                api.post("seller/apply", b, new ApiClient.Callback() {
                    public void onSuccess(String s) {
                        Ui.toast(MainActivity.this, "Application submitted for admin approval");
                        showAccount();
                    }
                    public void onError(String m) {
                        Ui.toast(MainActivity.this, m);
                    }
                });
            } catch (Exception ignored) {
            }
        });
        set(Ui.scroll(this, root));
    }

    private View accountAvatar(JSONObject u) {
        FrameLayout frame = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#E8F6ED"));
        bg.setStroke(Ui.dp(this, 4), Color.parseColor("#AAFFFFFF"));
        frame.setBackground(bg);

        String photo = u.optString("profileImage", "");
        if (!photo.isEmpty()) {
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ImageLoader.load(ApiClient.imageUrl(photo), image, R.drawable.rural_mart_logo);
            frame.addView(image, new FrameLayout.LayoutParams(-1, -1));
        } else {
            TextView initial = Ui.text(this, initials(u), 44, true);
            initial.setTextColor(getColor(R.color.green_700));
            initial.setGravity(Gravity.CENTER);
            frame.addView(initial, new FrameLayout.LayoutParams(-1, -1));
        }
        return frame;
    }

    private String initials(JSONObject u) {
        String n = u.optString("name", "U").trim();
        return n.isEmpty() ? "U" : n.substring(0, 1).toUpperCase();
    }

    private View profileField(String label, String value) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FAFDFB"));
        bg.setStroke(Ui.dp(this, 1), Color.parseColor("#E0EDE3"));
        bg.setCornerRadius(Ui.dp(this, 14));
        box.setBackground(bg);
        TextView l = Ui.text(this, label, 12, true);
        l.setTextColor(getColor(R.color.text_secondary));
        TextView v = Ui.text(this, value == null || value.trim().isEmpty() ? "Not added" : value, 15, true);
        v.setTextColor(getColor(R.color.text_primary));
        box.addView(l);
        box.addView(v);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, Ui.dp(this, 8), 0, 0);
        box.setLayoutParams(p);
        return box;
    }

    private LinearLayout.LayoutParams actionParams(boolean right) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 54), 1);
        p.setMargins(right ? Ui.dp(this, 6) : 0, Ui.dp(this, 10), right ? 0 : Ui.dp(this, 6), 0);
        return p;
    }

    private MaterialButton profileActionButton(String text) {
        MaterialButton button = Ui.button(this, text);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(false);
        button.setMaxLines(2);
        button.setIncludeFontPadding(false);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        return button;
    }

    private LinearLayout.LayoutParams actionGridParams(int index, int count) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 54), 1);
        int gap = Ui.dp(this, 5);
        p.setMargins(index == 0 ? 0 : gap, Ui.dp(this, 10), index == count - 1 ? 0 : gap, 0);
        return p;
    }

    private void saveProfile(TextInputEditText name, TextInputEditText email, TextInputEditText phone, TextInputEditText address,
                             TextInputEditText password, TextInputEditText confirmPassword, MaterialButton button) {
        long id = session.userId();
        if (id <= 0) return;
        String n = String.valueOf(name.getText()).trim();
        String e = String.valueOf(email.getText()).trim();
        String p = String.valueOf(password.getText());
        String cp = String.valueOf(confirmPassword.getText());
        if (n.isEmpty() || e.isEmpty()) {
            Ui.toast(this, "Name and email are required");
            return;
        }
        if (!p.isEmpty() && p.length() < 6) {
            Ui.toast(this, "Password must be at least 6 characters");
            return;
        }
        if (!p.equals(cp)) {
            Ui.toast(this, "Passwords do not match");
            return;
        }
        LinkedHashMap<String, String> fields = new LinkedHashMap<>();
        fields.put("name", n);
        fields.put("email", e);
        fields.put("phone", String.valueOf(phone.getText()).trim());
        fields.put("address", String.valueOf(address.getText()).trim());
        fields.put("password", p);
        button.setEnabled(false);
        button.setText("Saving...");
        api.putMultipart("auth/profile/" + id, fields, new ApiClient.Callback() {
            public void onSuccess(String s) {
                button.setEnabled(true);
                button.setText("Save Profile");
                try {
                    JSONObject r = new JSONObject(s);
                    JSONObject user = r.optJSONObject("user");
                    if (r.optBoolean("success") && user != null) {
                        session.save(user, session.token());
                        Ui.toast(MainActivity.this, "Profile updated successfully");
                        showAccount();
                    } else {
                        Ui.toast(MainActivity.this, r.optString("message", "Profile update failed"));
                    }
                } catch (Exception ex) {
                    Ui.toast(MainActivity.this, "Invalid profile response");
                }
            }
            public void onError(String m) {
                button.setEnabled(true);
                button.setText("Save Profile");
                Ui.toast(MainActivity.this, m);
            }
        });
    }

    private void refreshProfile() {
        long id = session.userId();
        if (id <= 0) return;
        api.get("auth/profile/" + id, new ApiClient.Callback() {
            public void onSuccess(String s) {
                try {
                    JSONObject r = new JSONObject(s);
                    JSONObject user = r.optJSONObject("user");
                    if (r.optBoolean("success") && user != null) {
                        session.save(user, session.token());
                        Ui.toast(MainActivity.this, "Profile refreshed");
                        showAccount();
                    } else {
                        Ui.toast(MainActivity.this, r.optString("message", "Could not refresh profile"));
                    }
                } catch (Exception e) {
                    Ui.toast(MainActivity.this, "Invalid profile response");
                }
            }
            public void onError(String m) {
                Ui.toast(MainActivity.this, m);
            }
        });
    }

    private class ProductArtView extends View {
        private final JSONObject product;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ProductArtView(android.content.Context context, JSONObject product) {
            super(context);
            this.product = product;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            String key = (product.optString("name") + " " + product.optString("categoryName")).toLowerCase();
            int[] colors = productColors(product.optString("categoryName", product.optString("name", "")));

            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
            bg.setBounds(0, 0, w, h);
            bg.setCornerRadius(Ui.dp(getContext(), 18));
            bg.draw(canvas);

            paint.setColor(Color.parseColor("#33FFFFFF"));
            canvas.drawCircle(w * .85f, h * .12f, w * .34f, paint);
            canvas.drawCircle(w * .12f, h * .85f, w * .32f, paint);

            paint.setColor(Color.parseColor("#EFFFFFFF"));
            android.graphics.RectF plate = new android.graphics.RectF(w * .18f, h * .20f, w * .82f, h * .72f);
            canvas.drawRoundRect(plate, Ui.dp(getContext(), 14), Ui.dp(getContext(), 14), paint);

            if (key.contains("tomato")) drawTomato(canvas, w, h);
            else if (key.contains("rice")) drawRice(canvas, w, h);
            else if (key.contains("oil")) drawBottle(canvas, w, h);
            else if (key.contains("egg")) drawEgg(canvas, w, h);
            else if (key.contains("honey")) drawHoney(canvas, w, h);
            else if (key.contains("mango")) drawMango(canvas, w, h);
            else if (key.contains("tea")) drawTea(canvas, w, h);
            else if (key.contains("basket")) drawBasket(canvas, w, h);
            else drawGeneric(canvas, w, h);

            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(Ui.dp(getContext(), 9));
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setColor(Color.WHITE);
            canvas.drawText(compactProductLabel(product), w / 2f, h - Ui.dp(getContext(), 9), paint);
        }

        private void drawTomato(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#DC2626"));
            c.drawCircle(w * .5f, h * .47f, w * .18f, paint);
            paint.setColor(Color.parseColor("#EF4444"));
            c.drawCircle(w * .43f, h * .42f, w * .08f, paint);
            paint.setColor(Color.parseColor("#65A30D"));
            c.drawRect(w * .48f, h * .25f, w * .53f, h * .36f, paint);
            c.drawOval(new android.graphics.RectF(w * .35f, h * .28f, w * .52f, h * .38f), paint);
            c.drawOval(new android.graphics.RectF(w * .49f, h * .28f, w * .66f, h * .38f), paint);
        }

        private void drawRice(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#F8FAFC"));
            c.drawRoundRect(new android.graphics.RectF(w * .34f, h * .25f, w * .66f, h * .70f), 18, 18, paint);
            paint.setColor(Color.parseColor("#0F5132"));
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(Ui.dp(getContext(), 20));
            c.drawText("R", w / 2f, h * .52f, paint);
            paint.setColor(Color.parseColor("#FACC15"));
            c.drawCircle(w * .42f, h * .30f, 4, paint);
            c.drawCircle(w * .56f, h * .32f, 4, paint);
        }

        private void drawBottle(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#BAE6FD"));
            c.drawRoundRect(new android.graphics.RectF(w * .39f, h * .28f, w * .61f, h * .66f), 14, 14, paint);
            paint.setColor(Color.parseColor("#F59E0B"));
            c.drawRoundRect(new android.graphics.RectF(w * .43f, h * .39f, w * .57f, h * .58f), 8, 8, paint);
            paint.setColor(Color.parseColor("#94A3B8"));
            c.drawRoundRect(new android.graphics.RectF(w * .42f, h * .22f, w * .58f, h * .29f), 8, 8, paint);
        }

        private void drawEgg(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#FDE68A"));
            c.drawOval(new android.graphics.RectF(w * .35f, h * .24f, w * .65f, h * .67f), paint);
            paint.setColor(Color.parseColor("#B45309"));
            c.drawOval(new android.graphics.RectF(w * .43f, h * .33f, w * .57f, h * .55f), paint);
        }

        private void drawHoney(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#92400E"));
            c.drawRoundRect(new android.graphics.RectF(w * .34f, h * .33f, w * .66f, h * .67f), 16, 16, paint);
            paint.setColor(Color.parseColor("#F59E0B"));
            c.drawRoundRect(new android.graphics.RectF(w * .38f, h * .27f, w * .62f, h * .42f), 12, 12, paint);
            paint.setColor(Color.parseColor("#78350F"));
            c.drawCircle(w * .50f, h * .24f, 8, paint);
        }

        private void drawMango(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#F59E0B"));
            c.drawOval(new android.graphics.RectF(w * .33f, h * .28f, w * .68f, h * .67f), paint);
            paint.setColor(Color.parseColor("#F97316"));
            c.drawCircle(w * .45f, h * .48f, w * .11f, paint);
            paint.setColor(Color.parseColor("#65A30D"));
            c.drawOval(new android.graphics.RectF(w * .48f, h * .20f, w * .70f, h * .31f), paint);
        }

        private void drawTea(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#16A34A"));
            c.drawRoundRect(new android.graphics.RectF(w * .35f, h * .38f, w * .64f, h * .66f), 12, 12, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5);
            c.drawArc(new android.graphics.RectF(w * .59f, h * .43f, w * .78f, h * .62f), -80, 180, false, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.parseColor("#94A3B8"));
            c.drawLine(w * .43f, h * .29f, w * .43f, h * .20f, paint);
            c.drawLine(w * .52f, h * .29f, w * .52f, h * .18f, paint);
            c.drawLine(w * .59f, h * .29f, w * .59f, h * .21f, paint);
        }

        private void drawBasket(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#B45309"));
            c.drawRoundRect(new android.graphics.RectF(w * .30f, h * .42f, w * .70f, h * .68f), 10, 10, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(6);
            c.drawArc(new android.graphics.RectF(w * .38f, h * .24f, w * .62f, h * .52f), 180, 180, false, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.parseColor("#FBBF24"));
            c.drawRect(w * .32f, h * .50f, w * .68f, h * .55f, paint);
        }

        private void drawGeneric(Canvas c, int w, int h) {
            paint.setColor(Color.parseColor("#0F5132"));
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(Ui.dp(getContext(), 32));
            c.drawText(productIcon(product), w / 2f, h * .56f, paint);
        }
    }
}
