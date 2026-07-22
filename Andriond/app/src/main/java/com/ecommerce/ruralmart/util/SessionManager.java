package com.ecommerce.ruralmart.util;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

public class SessionManager {
    private static final String PREF = "rural_mart_session";
    private final SharedPreferences prefs;
    public SessionManager(Context c) { prefs = c.getSharedPreferences(PREF, Context.MODE_PRIVATE); }
    public void save(JSONObject user, String token) {
        prefs.edit().putString("user", user == null ? "" : user.toString()).putString("token", token == null ? "" : token).apply();
    }
    public JSONObject user() { try { return new JSONObject(prefs.getString("user", "{}")); } catch (Exception e) { return new JSONObject(); } }
    public long userId() { return user().optLong("id", 0); }
    public String role() { return user().optString("role", "customer").toLowerCase(); }
    public String token() { return prefs.getString("token", ""); }
    public boolean loggedIn() { return userId() > 0; }
    public boolean isSeller() { String r = role(); return r.equals("seller") || r.equals("vendor"); }
    public void clear() { prefs.edit().clear().apply(); }
}
