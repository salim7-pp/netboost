package com.netboost.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

/** Functions the page can call as window.Android.* */
public class Bridge {
    private final Activity a;

    Bridge(Activity a) { this.a = a; }

    @JavascriptInterface
    public boolean settings(String action) {
        try {
            a.startActivity(new Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (Exception e) { return false; }
    }

    @JavascriptInterface
    public boolean web(String url) {
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (Exception e) { return false; }
    }

    @JavascriptInterface
    public boolean copy(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("dns", text));
            return true;
        } catch (Exception e) { return false; }
    }

    @JavascriptInterface
    public int sdk() { return Build.VERSION.SDK_INT; }

    @JavascriptInterface
    public String getDns() {
        try {
            ContentResolver cr = a.getContentResolver();
            return Settings.Global.getString(cr, "private_dns_mode") + "|"
                 + Settings.Global.getString(cr, "private_dns_specifier");
        } catch (Exception e) { return "|"; }
    }

    /** Needs WRITE_SECURE_SETTINGS, granted once over ADB. Empty host = back to automatic. */
    @JavascriptInterface
    public boolean setDns(String host) {
        try {
            ContentResolver cr = a.getContentResolver();
            if (host == null || host.isEmpty()) {
                Settings.Global.putString(cr, "private_dns_mode", "opportunistic");
            } else {
                Settings.Global.putString(cr, "private_dns_specifier", host);
                Settings.Global.putString(cr, "private_dns_mode", "hostname");
            }
            return true;
        } catch (Exception e) { return false; }
    }
}
