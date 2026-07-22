package com.ecommerce.ruralmart.ui;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.ecommerce.ruralmart.R;
import com.ecommerce.ruralmart.api.ApiClient;
import com.ecommerce.ruralmart.util.ImageLoader;
import com.ecommerce.ruralmart.util.SessionManager;
import com.ecommerce.ruralmart.util.Ui;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

public class SellerActivity extends AppCompatActivity {
    private FrameLayout content;
    private ApiClient api;
    private SessionManager session;
    private long sellerId;
    private JSONObject seller = new JSONObject();
    private JSONArray categories = new JSONArray();
    private JSONArray brands = new JSONArray();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller);

        api = new ApiClient(this);
        session = new SessionManager(this);
        content = findViewById(R.id.sellerContent);
        loadLookups();

        MaterialToolbar toolbar = findViewById(R.id.sellerToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        MaterialButtonToggleGroup tabs = findViewById(R.id.sellerTabs);
        tabs.check(R.id.tabDashboard);
        tabs.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked || sellerId == 0) return;
            if (checkedId == R.id.tabDashboard) dashboard();
            else if (checkedId == R.id.tabProducts) products();
            else if (checkedId == R.id.tabAdd) addProduct();
            else if (checkedId == R.id.tabOrders) orders();
            else if (checkedId == R.id.tabFinance) finance();
        });

        loadSeller();
    }

    private void setContent(View view) {
        content.removeAllViews();
        content.addView(view, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private void loadLookups() {
        api.get("category/getall", new ApiClient.Callback() {
            public void onSuccess(String body) {
                try { categories = parseArray(body); } catch (Exception ignored) {}
            }
            public void onError(String message) {}
        });
        api.get("brand/getall", new ApiClient.Callback() {
            public void onSuccess(String body) {
                try { brands = parseArray(body); } catch (Exception ignored) {}
            }
            public void onError(String message) {}
        });
    }

    private void loadSeller() {
        LinearLayout loading = Ui.vertical(this);
        loading.addView(new ProgressBar(this));
        setContent(loading);

        api.get("seller/user/" + session.userId(), new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                try {
                    JSONObject raw = new JSONObject(body);
                    JSONObject wrapped = raw.optJSONObject("data");
                    seller = wrapped == null ? raw : wrapped;
                    sellerId = seller.optLong("id", 0);
                    if (sellerId <= 0) {
                        showError("Seller profile was found but seller ID is missing.");
                        return;
                    }

                    // Load current tab content
                    MaterialButtonToggleGroup tabs = findViewById(R.id.sellerTabs);
                    int checkedId = tabs.getCheckedButtonId();
                    if (checkedId == R.id.tabProducts) products();
                    else if (checkedId == R.id.tabAdd) addProduct();
                    else if (checkedId == R.id.tabOrders) orders();
                    else if (checkedId == R.id.tabFinance) finance();
                    else dashboard();
                } catch (Exception e) {
                    showError("Seller profile response is invalid.");
                }
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });
    }

    private void showError(String message) {
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, message, 18, true));
        MaterialButton retry = Ui.button(this, "Retry");
        retry.setOnClickListener(v -> loadSeller());
        root.addView(retry);
        setContent(root);
    }

    private void dashboard() {
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, seller.optString("shopName", "My Shop"), 28, true));
        root.addView(Ui.text(this, "Status: " + seller.optString("status", "APPROVED"), 15, true));
        root.addView(Ui.text(this,
                "Commission rate: " + seller.optDouble("commissionRate", 10) + "%",
                15, false));

        LinearLayout stats = Ui.vertical(this);
        stats.setPadding(0, Ui.dp(this, 8), 0, 0);
        root.addView(stats);

        api.get("order/seller/" + sellerId + "/dashboard", new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                try {
                    JSONObject data = parseData(body);
                    stats.removeAllViews();
                    stats.addView(statCard("Total orders", data.optString("totalOrders", "0")));
                    stats.addView(statCard("Pending", data.optString("pendingOrders", "0")));
                    stats.addView(statCard("Delivered", data.optString("deliveredOrders", "0")));
                    stats.addView(statCard("Total sales", "BDT " + data.optString("totalSales", "0")));
                } catch (Exception e) {
                    stats.addView(Ui.text(SellerActivity.this,
                            "Dashboard summary unavailable.", 15, false));
                }
            }

            @Override
            public void onError(String message) {
                stats.addView(Ui.text(SellerActivity.this, message, 15, false));
            }
        });

        setContent(Ui.scroll(this, root));
    }

    private View statCard(String label, String value) {
        MaterialCardView card = Ui.card(this);
        LinearLayout body = Ui.vertical(this);
        body.setPadding(0, 0, 0, 0);
        body.addView(Ui.text(this, value, 25, true));
        body.addView(Ui.text(this, label, 14, false));
        card.addView(body);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, Ui.dp(this, 10));
        card.setLayoutParams(params);
        return card;
    }

    private void products() {
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, "My Products", 25, true));
        LinearLayout list = Ui.vertical(this);
        list.setPadding(0, Ui.dp(this, 8), 0, 0);
        root.addView(list);
        list.addView(new ProgressBar(this));
        setContent(Ui.scroll(this, root));

        api.get("product/seller/" + sellerId, new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                list.removeAllViews();
                try {
                    JSONArray products = parseArray(body);
                    if (products.length() == 0) {
                        list.addView(Ui.text(SellerActivity.this, "No products yet.", 16, false));
                    }
                    for (int i = 0; i < products.length(); i++) {
                        JSONObject product = products.optJSONObject(i);
                        if (product != null) list.addView(sellerProductCard(product));
                    }
                } catch (Exception e) {
                    list.addView(Ui.text(SellerActivity.this,
                            "Could not read seller products.", 15, false));
                }
            }

            @Override
            public void onError(String message) {
                list.removeAllViews();
                list.addView(Ui.text(SellerActivity.this, message, 15, false));
            }
        });
    }

    private View sellerProductCard(JSONObject product) {
        MaterialCardView card = Ui.card(this);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ImageLoader.load(ApiClient.imageUrl(product.optString("image")),
                image, R.drawable.rural_mart_logo);
        row.addView(image, new LinearLayout.LayoutParams(
                Ui.dp(this, 82), Ui.dp(this, 82)));

        LinearLayout text = Ui.vertical(this);
        text.setPadding(Ui.dp(this, 12), 0, 0, 0);
        text.addView(Ui.text(this, product.optString("name", "Product"), 17, true));
        text.addView(Ui.text(this,
                "BDT " + product.optDouble("price") + " - Stock " + product.optInt("stock"),
                14, false));
        text.addView(Ui.text(this,
                "Approval: " + product.optString("approvalStatus", "PENDING"),
                13, true));
        row.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(row);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, Ui.dp(this, 10));
        card.setLayoutParams(params);
        return card;
    }

    private void addProduct() {
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, "Create Product", 25, true));
        root.addView(Ui.text(this,
                "The product will be visible after admin approval.", 14, false));

        root.addView(sectionTitle("Basic Information"));
        TextInputEditText name = Ui.input(this, root, "Product name", InputType.TYPE_CLASS_TEXT);
        TextInputEditText nameBn = Ui.input(this, root, "Product name Bangla (optional)", InputType.TYPE_CLASS_TEXT);
        TextInputEditText description = Ui.input(this, root, "Description",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        TextInputEditText origin = Ui.input(this, root, "Origin area / village", InputType.TYPE_CLASS_TEXT);
        TextInputEditText artisanStory = Ui.input(this, root, "Artisan story", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        TextInputEditText craftProcess = Ui.input(this, root, "Craft process", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        root.addView(sectionTitle("Pricing & Stock"));
        TextInputEditText price = Ui.input(this, root, "Price", numberDecimal());
        TextInputEditText sale = Ui.input(this, root, "Sale price (optional)", numberDecimal());
        TextInputEditText stock = Ui.input(this, root, "Stock quantity", InputType.TYPE_CLASS_NUMBER);
        TextInputEditText sku = Ui.input(this, root, "SKU", InputType.TYPE_CLASS_TEXT);
        TextInputEditText unit = Ui.input(this, root, "Unit", InputType.TYPE_CLASS_TEXT);
        unit.setText("piece");
        TextInputEditText weight = Ui.input(this, root, "Weight (optional)", numberDecimal());
        TextInputEditText minimumOrder = Ui.input(this, root, "Minimum order quantity", InputType.TYPE_CLASS_NUMBER);
        minimumOrder.setText("1");

        root.addView(sectionTitle("Category & Brand"));
        Spinner category = lookupSpinner(categories, "Select category");
        root.addView(category);
        Spinner brand = lookupSpinner(brands, "Select brand (optional)");
        root.addView(brand);

        root.addView(sectionTitle("Dates & Delivery"));
        TextInputEditText productionDate = Ui.input(this, root, "Production date (YYYY-MM-DD)", InputType.TYPE_CLASS_TEXT);
        TextInputEditText expiryDate = Ui.input(this, root, "Expiry date (YYYY-MM-DD)", InputType.TYPE_CLASS_TEXT);
        TextInputEditText deliveryAreas = Ui.input(this, root, "Delivery areas", InputType.TYPE_CLASS_TEXT);
        TextInputEditText estimatedDays = Ui.input(this, root, "Estimated production days", InputType.TYPE_CLASS_NUMBER);

        root.addView(sectionTitle("Status & Visibility"));
        Spinner status = spinner(new String[]{"active", "draft", "inactive"});
        root.addView(status);
        Spinner featured = spinner(new String[]{"Featured: No", "Featured: Yes"});
        root.addView(featured);
        Spinner onSale = spinner(new String[]{"On Sale: Auto", "On Sale: Yes", "On Sale: No"});
        root.addView(onSale);
        Spinner preorder = spinner(new String[]{"Pre-order: No", "Pre-order: Yes"});
        root.addView(preorder);
        Spinner organic = spinner(new String[]{"Organic: No", "Organic: Yes"});
        root.addView(organic);
        Spinner returns = spinner(new String[]{"Return Available: Yes", "Return Available: No"});
        root.addView(returns);

        MaterialButton submit = Ui.button(this, "Submit Product");
        root.addView(submit);
        submit.setOnClickListener(v -> {
            String productName = text(name);
            String productPrice = text(price);
            String categoryId = selectedLookupId(category);
            if (productName.isEmpty() || productPrice.isEmpty() || categoryId.isEmpty()) {
                Ui.toast(this, "Name, price and category are required.");
                return;
            }

            Map<String, String> fields = new LinkedHashMap<>();
            fields.put("name", productName);
            fields.put("nameBn", text(nameBn));
            fields.put("price", productPrice);
            fields.put("salePrice", text(sale));
            fields.put("stock", text(stock).isEmpty() ? "0" : text(stock));
            fields.put("sku", text(sku));
            fields.put("unit", text(unit).isEmpty() ? "piece" : text(unit));
            putIfPresent(fields, "weight", text(weight));
            fields.put("minimumOrderQuantity", text(minimumOrder).isEmpty() ? "1" : text(minimumOrder));
            fields.put("categoryId", categoryId);
            putIfPresent(fields, "brandId", selectedLookupId(brand));
            fields.put("sellerId", String.valueOf(sellerId));
            fields.put("description", text(description));
            fields.put("originArea", text(origin));
            fields.put("artisanStory", text(artisanStory));
            fields.put("craftProcess", text(craftProcess));
            putIfPresent(fields, "productionDate", text(productionDate));
            putIfPresent(fields, "expiryDate", text(expiryDate));
            fields.put("deliveryAreas", text(deliveryAreas));
            putIfPresent(fields, "estimatedProductionDays", text(estimatedDays));
            fields.put("status", String.valueOf(status.getSelectedItem()));
            fields.put("preOrderAvailable", yesSelected(preorder));
            fields.put("organic", yesSelected(organic));
            fields.put("returnAvailable", String.valueOf(!String.valueOf(returns.getSelectedItem()).contains("No")));
            fields.put("isFeatured", yesSelected(featured));
            String saleChoice = String.valueOf(onSale.getSelectedItem());
            fields.put("isOnSale", saleChoice.contains("Auto") ? String.valueOf(!text(sale).isEmpty()) : String.valueOf(saleChoice.contains("Yes")));

            submit.setEnabled(false);
            api.postMultipart("product/create", fields, new ApiClient.Callback() {
                @Override
                public void onSuccess(String body) {
                    submit.setEnabled(true);
                    Ui.toast(SellerActivity.this, "Product submitted for approval.");
                    products();
                }

                @Override
                public void onError(String message) {
                    submit.setEnabled(true);
                    Ui.toast(SellerActivity.this, message);
                }
            });
        });

        setContent(Ui.scroll(this, root));
    }

    private void orders() {
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, "Seller Orders", 25, true));
        LinearLayout list = Ui.vertical(this);
        list.setPadding(0, Ui.dp(this, 8), 0, 0);
        root.addView(list);
        list.addView(new ProgressBar(this));
        setContent(Ui.scroll(this, root));

        api.get("order/seller/" + sellerId, new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                list.removeAllViews();
                try {
                    JSONArray orders = parseArray(body);
                    if (orders.length() == 0) {
                        list.addView(Ui.text(SellerActivity.this, "No seller orders.", 16, false));
                    }
                    for (int i = 0; i < orders.length(); i++) {
                        JSONObject order = orders.optJSONObject(i);
                        if (order != null) list.addView(orderCard(order));
                    }
                } catch (Exception e) {
                    list.addView(Ui.text(SellerActivity.this,
                            "Could not read seller orders.", 15, false));
                }
            }

            @Override
            public void onError(String message) {
                list.removeAllViews();
                list.addView(Ui.text(SellerActivity.this, message, 15, false));
            }
        });
    }

    private View orderCard(JSONObject order) {
        MaterialCardView card = Ui.card(this);
        LinearLayout body = Ui.vertical(this);
        body.setPadding(0, 0, 0, 0);
        body.addView(Ui.text(this, order.optString("orderCode", "Order"), 18, true));
        body.addView(Ui.text(this,
                order.optString("customerName") + " - BDT " + order.optDouble("totalAmount"),
                14, false));
        body.addView(Ui.text(this, "Status: " + order.optString("status"), 14, true));

        Spinner status = new Spinner(this);
        status.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"ACCEPTED", "PROCESSING", "PACKED", "READY_FOR_PICKUP", "SHIPPED"}));
        body.addView(status);

        MaterialButton update = Ui.button(this, "Update Status");
        body.addView(update);
        long orderId = order.optLong("id");
        update.setOnClickListener(v -> api.patch("order/" + orderId + "/status",
                json("status", String.valueOf(status.getSelectedItem())),
                new ApiClient.Callback() {
                    @Override
                    public void onSuccess(String response) {
                        Ui.toast(SellerActivity.this, "Status updated.");
                        orders();
                    }

                    @Override
                    public void onError(String message) {
                        Ui.toast(SellerActivity.this, message);
                    }
                }));

        card.addView(body);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, Ui.dp(this, 10));
        card.setLayoutParams(params);
        return card;
    }

    private void finance() {
        LinearLayout root = Ui.vertical(this);
        root.addView(Ui.text(this, "Finance & Commission", 25, true));
        LinearLayout walletBox = Ui.vertical(this);
        walletBox.setPadding(0, Ui.dp(this, 8), 0, 0);
        root.addView(walletBox);
        setContent(Ui.scroll(this, root));

        api.get("finance/seller/" + sellerId + "/wallet", new ApiClient.Callback() {
            @Override
            public void onSuccess(String body) {
                try {
                    JSONObject wallet = parseData(body);
                    walletBox.removeAllViews();
                    walletBox.addView(statCard("Available balance", "BDT " + wallet.optDouble("availableBalance")));
                    walletBox.addView(statCard("Pending balance", "BDT " + wallet.optDouble("pendingBalance")));
                    walletBox.addView(statCard("On hold", "BDT " + wallet.optDouble("onHoldBalance")));
                    walletBox.addView(statCard("Withdrawn", "BDT " + wallet.optDouble("withdrawnBalance")));

                    TextInputEditText amount = Ui.input(SellerActivity.this, walletBox,
                            "Withdrawal amount (minimum 500)", numberDecimal());
                    MaterialButton request = Ui.button(SellerActivity.this, "Request Withdrawal");
                    walletBox.addView(request);
                    request.setOnClickListener(v -> requestWithdrawal(amount));
                    loadCommissionAndWithdrawHistory(walletBox);
                } catch (Exception e) {
                    walletBox.addView(Ui.text(SellerActivity.this,
                            "Wallet response is invalid.", 15, false));
                }
            }

            @Override
            public void onError(String message) {
                walletBox.addView(Ui.text(SellerActivity.this, message, 15, false));
            }
        });

        root.addView(Ui.text(this,
                "Commission is released after delivery and payment verification. Refunds automatically reverse seller earnings.",
                14, false));
    }

    private void loadCommissionAndWithdrawHistory(LinearLayout box) {
        box.addView(sectionTitle("Commissions"));
        api.get("commission/seller/" + sellerId + "/summary", new ApiClient.Callback() {
            public void onSuccess(String body) {
                try {
                    JSONObject s = new JSONObject(body);
                    box.addView(Ui.text(SellerActivity.this, "Payable: BDT " + s.optDouble("payableAmount", s.optDouble("payable", 0)), 14, true));
                    box.addView(Ui.text(SellerActivity.this, "Pending: BDT " + s.optDouble("pendingAmount", s.optDouble("pending", 0)), 14, false));
                } catch (Exception ignored) {}
            }
            public void onError(String message) {}
        });
        api.get("commission/seller/" + sellerId, new ApiClient.Callback() {
            public void onSuccess(String body) {
                try {
                    JSONArray rows = parseArray(body);
                    for (int i = 0; i < Math.min(rows.length(), 5); i++) {
                        JSONObject c = rows.optJSONObject(i);
                        if (c != null) box.addView(Ui.text(SellerActivity.this, c.optString("status", "PENDING") + " - BDT " + c.optDouble("sellerAmount", c.optDouble("amount", 0)), 13, false));
                    }
                } catch (Exception ignored) {}
            }
            public void onError(String message) {}
        });
        box.addView(sectionTitle("Withdrawal History"));
        api.get("seller/withdraw/seller/" + sellerId, new ApiClient.Callback() {
            public void onSuccess(String body) {
                try {
                    JSONArray rows = parseArray(body);
                    if (rows.length() == 0) box.addView(Ui.text(SellerActivity.this, "No withdrawal requests yet.", 13, false));
                    for (int i = 0; i < rows.length(); i++) {
                        JSONObject w = rows.optJSONObject(i);
                        if (w != null) box.addView(Ui.text(SellerActivity.this, w.optString("status", "PENDING") + " - BDT " + w.optDouble("amount"), 13, false));
                    }
                } catch (Exception ignored) {}
            }
            public void onError(String message) {}
        });
    }

    private void requestWithdrawal(TextInputEditText amountInput) {
        try {
            double amount = Double.parseDouble(text(amountInput));
            JSONObject body = new JSONObject().put("amount", amount);
            // Backend endpoint is /seller/withdraw/request/{sellerId}
            api.post("seller/withdraw/request/" + sellerId, body, new ApiClient.Callback() {
                @Override
                public void onSuccess(String response) {
                    Ui.toast(SellerActivity.this, "Withdrawal request submitted.");
                }

                @Override
                public void onError(String message) {
                    Ui.toast(SellerActivity.this, message);
                }
            });
        } catch (Exception e) {
            Ui.toast(this, "Enter a valid withdrawal amount.");
        }
    }

    private int numberDecimal() {
        return InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL;
    }

    private View sectionTitle(String title) {
        return Ui.text(this, title, 18, true);
    }

    private Spinner spinner(String[] values) {
        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, values));
        return spinner;
    }

    private Spinner lookupSpinner(JSONArray rows, String placeholder) {
        java.util.ArrayList<String> labels = new java.util.ArrayList<>();
        labels.add("0 - " + placeholder);
        for (int i = 0; i < rows.length(); i++) {
            JSONObject o = rows.optJSONObject(i);
            if (o == null) continue;
            String name = o.optString("name", o.optString("categoryName", o.optString("shopName", "Item")));
            labels.add(o.optLong("id", 0) + " - " + name);
        }
        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        return spinner;
    }

    private String selectedLookupId(Spinner spinner) {
        String label = String.valueOf(spinner.getSelectedItem());
        int split = label.indexOf(" - ");
        String id = split > 0 ? label.substring(0, split).trim() : "";
        return "0".equals(id) ? "" : id;
    }

    private void putIfPresent(Map<String, String> fields, String key, String value) {
        if (value != null && !value.trim().isEmpty()) fields.put(key, value.trim());
    }

    private String yesSelected(Spinner spinner) {
        return String.valueOf(String.valueOf(spinner.getSelectedItem()).contains("Yes"));
    }

    private String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private JSONObject json(String key, String value) {
        try {
            return new JSONObject().put(key, value);
        } catch (Exception ignored) {
            return new JSONObject();
        }
    }

    private JSONObject parseData(String body) throws Exception {
        JSONObject obj = new JSONObject(body);
        return obj.optJSONObject("data") != null ? obj.optJSONObject("data") : obj;
    }

    private JSONArray parseArray(String body) throws Exception {
        try {
            return new JSONArray(body);
        } catch (Exception e) {
            JSONObject obj = new JSONObject(body);
            return obj.getJSONArray("data");
        }
    }
}
