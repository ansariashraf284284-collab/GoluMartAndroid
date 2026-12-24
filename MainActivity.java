package com.golumart.shop;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String HOME = "https://www.golumart.com/";
    private WebView webView;
    private TextView[] tabs = new TextView[4];

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(9,38,91));
        getWindow().setNavigationBarColor(Color.rgb(9,38,91));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Uri uri = Uri.parse(url);
                String scheme = uri.getScheme() == null ? "" : uri.getScheme();
                if (scheme.equals("http") || scheme.equals("https")) {
                    String host = uri.getHost() == null ? "" : uri.getHost();
                    if (host.equals("golumart.com") || host.endsWith(".golumart.com")) return false;
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    return true;
                }
                try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "This link cannot be opened", Toast.LENGTH_SHORT).show(); }
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.rgb(9,38,91));
        String[] labels = {"⌂\nHome", "▦\nCategories", "🛒\nCart", "♙\nAccount"};
        for (int i=0; i<4; i++) {
            final int index = i;
            TextView t = new TextView(this);
            tabs[i] = t;
            t.setText(labels[i]);
            t.setTextColor(Color.WHITE);
            t.setTextSize(12);
            t.setGravity(Gravity.CENTER);
            t.setPadding(3, 10, 3, 10);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            t.setOnClickListener(v -> navigateTab(index));
            nav.addView(t);
        }
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(nav);
        setContentView(root);
        selectTab(0);
        webView.loadUrl(HOME);
    }

    private void selectTab(int selected) {
        for (int i=0; i<tabs.length; i++) {
            tabs[i].setBackgroundColor(i == selected ? Color.rgb(24,68,125) : Color.TRANSPARENT);
        }
    }

    private void navigateTab(int index) {
        selectTab(index);
        // Load the store home page; the store's own navigation remains authoritative.
        // Replace these destinations with verified JoonWeb storefront URLs when available.
        if (index == 0) webView.loadUrl(HOME);
        else {
            String[] terms = {"", "Categories", "Cart", "Account"};
            webView.evaluateJavascript(
                "(function(){var wanted='" + terms[index].toLowerCase() + "';" +
                "var links=[...document.querySelectorAll('a')];" +
                "var a=links.find(x=>(x.innerText||x.getAttribute('aria-label')||'').toLowerCase().includes(wanted));" +
                "if(a){a.click();return 'opened';} return 'notfound';})()", result -> {
                    if ("\"notfound\"".equals(result)) {
                        Toast.makeText(this, terms[index] + " link was not found on the store page.", Toast.LENGTH_SHORT).show();
                    }
                });
        }
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
