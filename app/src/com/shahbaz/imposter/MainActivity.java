package com.shahbaz.imposter;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.ValueCallback;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends Activity {
    private WebView web;
    private int insetTopPx = 0;
    private int insetBottomPx = 0;
    private long lastBackAtMs = 0;
    private static final long DOUBLE_BACK_WINDOW_MS = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ensureComponentsEnabled();
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // Edge-to-edge: transparent bars, app background flows underneath.
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setStatusBarContrastEnforced(false);
            w.setNavigationBarContrastEnforced(false);
        }
        View decor = w.getDecorView();
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        decor.setSystemUiVisibility(flags);
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
        }
        // Initial icon contrast from system night mode; page refines on load.
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        applyBarIcons(night);

        web = new WebView(this);
        web.setBackgroundColor(Color.TRANSPARENT);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(false);
        s.setUseWideViewPort(false);
        s.setSupportZoom(false);
        s.setTextZoom(100);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                pushInsets();
            }
        });
        // Real system-bar insets -> CSS variables (env() is 0 in WebView).
        web.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                    insetTopPx = bars.top;
                    insetBottomPx = bars.bottom;
                } else {
                    insetTopPx = insets.getSystemWindowInsetTop();
                    insetBottomPx = insets.getSystemWindowInsetBottom();
                }
                pushInsets();
                return insets;
            }
        });
        setContentView(web);
        web.requestApplyInsets();
        web.loadUrl("file:///android_asset/index.html");
        // API 33+ predictive back / back gesture: route through double-back logic.
        try {
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                new android.window.OnBackInvokedCallback() {
                    @Override public void onBackInvoked() { handleBack(); }
                });
        }
        } catch (Exception ignored) {}
    }

    /** Stable launcher icon aliases. NEVER remove/rename these. */
    private static final String[] ICON_ALIASES = {
        "IconDefault", "IconAccentBlue", "IconAccentIndigo", "IconAccentPurple",
        "IconAccentPink", "IconAccentRed", "IconAccentOrange", "IconAccentGreen",
        "IconAccentTeal",
        "IconRedWhite", "IconRedGraphite", "IconRedNavy", "IconRedCream",
        "IconBlueWhite", "IconBlueGraphite", "IconBlueNavy", "IconBlueCream",
        "IconIndigoWhite", "IconIndigoGraphite", "IconIndigoNavy", "IconIndigoCream",
        "IconPurpleWhite", "IconPurpleGraphite", "IconPurpleNavy", "IconPurpleCream",
        "IconPinkWhite", "IconPinkGraphite", "IconPinkNavy", "IconPinkCream",
        "IconOrangeWhite", "IconOrangeGraphite", "IconOrangeNavy", "IconOrangeCream",
        "IconGreenWhite", "IconGreenGraphite", "IconGreenNavy", "IconGreenCream",
        "IconTealWhite", "IconTealGraphite", "IconTealNavy", "IconTealCream"
    };

    /**
     * Self-heal: re-enable MainActivity and the legacy aliases (no LAUNCHER
     * filter, so no drawer duplicates; revives old home-screen shortcuts).
     * The chosen stable alias is re-enabled by JS via setAppIcon on launch.
     * Fully guarded: a failure here can never crash startup.
     */
    private void ensureComponentsEnabled() {
        try {
            PackageManager pm = getPackageManager();
            String[] names = {"MainActivity", "IconAccent2", "IconCustom"}; // stable icon aliases managed by setAppIcon
            for (String n : names) {
                try {
                    pm.setComponentEnabledSetting(
                        new ComponentName(getPackageName(), getPackageName() + "." + n),
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        PackageManager.DONT_KILL_APP);
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    private void pushInsets() {
        if (web == null) return;
        float density = getResources().getDisplayMetrics().density;
        final float top = insetTopPx / density;
        final float bottom = insetBottomPx / density;
        web.post(new Runnable() {
            @Override
            public void run() {
                web.evaluateJavascript(
                    "document.documentElement.style.setProperty('--sat','" + top + "px');"
                    + "document.documentElement.style.setProperty('--sab','" + bottom + "px');",
                    null);
            }
        });
    }

    /** darkTheme=true -> light icons; false -> dark icons. */
    private void applyBarIcons(final boolean darkTheme) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                View decor = getWindow().getDecorView();
                int vis = decor.getSystemUiVisibility();
                int light = 0;
                if (Build.VERSION.SDK_INT >= 23) light |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) light |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                if (darkTheme) vis &= ~light; else vis |= light;
                decor.setSystemUiVisibility(vis);
            }
        });
    }

    private void vibrateMs(final long ms) {
        if (ms <= 0) return;
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 26) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(ms);
            }
        } catch (Exception ignored) {}
    }

    private void vibratePattern(final long[] pattern) {
        if (pattern == null || pattern.length == 0) return;
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 26) {
                v.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                v.vibrate(pattern, -1);
            }
        } catch (Exception ignored) {}
    }

    public class Bridge {
        @JavascriptInterface
        public void setDarkBars(boolean darkTheme) {
            applyBarIcons(darkTheme);
        }

/**
         * Real launcher icon switching (v4.46): enable the chosen stable
         * alias FIRST, then disable the other stable aliases, so exactly
         * one LAUNCHER entry exists at all times. MainActivity and legacy
         * aliases are never disabled. Unknown names fall back to IconDefault.
         * Fully guarded so it can never crash the app.
         */
        @JavascriptInterface
        public void setAppIcon(final String alias) {
            try {
                String chosen = "IconDefault";
                if (alias != null) {
                    for (String a : ICON_ALIASES) if (a.equals(alias)) chosen = a;
                }
                final String target = chosen;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try {
                            ensureComponentsEnabled();
                            PackageManager pm = getPackageManager();
                            // 1) enable chosen first: an entry always exists
                            try {
                                pm.setComponentEnabledSetting(
                                    new ComponentName(getPackageName(), getPackageName() + "." + target),
                                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                                    PackageManager.DONT_KILL_APP);
                            } catch (Exception ignored) {}
                            // 2) then disable the other stable aliases
                            for (String a : ICON_ALIASES) {
                                if (a.equals(target)) continue;
                                try {
                                    pm.setComponentEnabledSetting(
                                        new ComponentName(getPackageName(), getPackageName() + "." + a),
                                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                                        PackageManager.DONT_KILL_APP);
                                } catch (Exception ignored) {}
                            }
                        } catch (Exception ignored) {}
                    }
                });
            } catch (Exception ignored) {}
        }

        /**
         * Apply exact colours to the home-screen icon silently: generate
         * the bitmap at runtime and update the dynamic shortcut, which
         * refreshes an already-pinned copy in place. Never requests
         * pinning -- no "Add icon to home screen" popup (v4.45).
         */
        @JavascriptInterface
        public void applyLauncherIcon(final String iHex, final String bgHex) {
            if (Build.VERSION.SDK_INT < 25) return;
            runOnUiThread(new Runnable() {
                @Override public void run() { applyLauncherIconNow(iHex, bgHex); }
            });
        }

        @JavascriptInterface
        public void haptic(final int ms) {
            runOnUiThread(new Runnable() {
                @Override public void run() { vibrateMs(ms); }
            });
        }

        @JavascriptInterface
        public void hapticPattern(final String csv) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (csv == null || csv.isEmpty()) return;
                    String[] parts = csv.split(",");
                    long[] pattern = new long[parts.length + 1];
                    pattern[0] = 0;
                    for (int i = 0; i < parts.length; i++) {
                        try { pattern[i + 1] = Long.parseLong(parts[i].trim()); }
                        catch (NumberFormatException e) { pattern[i + 1] = 0; }
                    }
                    vibratePattern(pattern);
                }
            });
        }
    }

    private int parseHexColour(String hex, int fallback) {
        try {
            if (hex != null && hex.matches("#[0-9a-fA-F]{6}")) {
                return Color.parseColor(hex);
            }
        } catch (Exception ignored) {}
        return fallback;
    }

    /** Rounded-square bg + bold lowercase i, exact colours, safe-zone padding. */
    private Bitmap makeIconBitmap(int iColour, int bgColour) {
        int size = 432;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(bgColour);
        canvas.drawRoundRect(new RectF(0, 0, size, size), 96, 96, paint);
        // Map the in-app 24-unit i geometry into the centre safe zone.
        float scale = size * 0.58f / 24f;
        float ox = (size - 24f * scale) / 2f;
        float oy = (size - 24f * scale) / 2f;
        paint.setColor(iColour);
        canvas.drawCircle(ox + 12f * scale, oy + 6.5f * scale, 2.25f * scale, paint);
        canvas.drawRoundRect(new RectF(
                ox + 10.13f * scale, oy + 10.75f * scale,
                ox + (10.13f + 3.74f) * scale, oy + (10.75f + 9f) * scale),
                0.96f * scale, 0.96f * scale, paint);
        return bmp;
    }

    private void applyLauncherIconNow(String iHex, String bgHex) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = getSystemService(ShortcutManager.class);
            if (sm == null) return;
            int iColour = parseHexColour(iHex, Color.parseColor("#ff3b30"));
            int bgColour = parseHexColour(bgHex, Color.BLACK);
            Intent intent = new Intent(this, MainActivity.class);
            intent.setAction(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            ShortcutInfo info = new ShortcutInfo.Builder(this, "imposter_main_icon")
                    .setShortLabel("Imposter")
                    .setLongLabel("Imposter")
                    .setIcon(Icon.createWithBitmap(makeIconBitmap(iColour, bgColour)))
                    .setIntent(intent)
                    .build();
            List<ShortcutInfo> list = Arrays.asList(info);
            try { sm.setDynamicShortcuts(list); } catch (Exception ignored) {}
            // Refreshes the icon of an already-pinned copy in place.
            try { sm.updateShortcuts(list); } catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }

    @Override
    public void onBackPressed() {
        // Pre-API 33 back button/gesture. On API 33+ the OnBackInvokedCallback
        // registered in onCreate handles it instead.
        handleBack();
    }

    /**
     * Back routing: JS gets first say via window.__handleBack() -- it closes
     * the settings sheet if open, shows the "Leave game? / Keep playing"
     * dialog mid-game (or dismisses it), and returns true when handled.
     * Only on setup screens does it return false, and then the existing
     * double-swipe-to-exit runs. Both the API 33+ predictive-back callback
     * and onBackPressed() route through here.
     */
    private void handleBack() {
        if (web == null) { doubleBackOrWarn(); return; }
        web.evaluateJavascript(
            "(function(){try{if(window.__handleBack)return !!window.__handleBack();"
            + "return !!(window.__closeSheetIfOpen&&window.__closeSheetIfOpen());}catch(e){return false;}})()",
            new ValueCallback<String>() {
                @Override public void onReceiveValue(String value) {
                    if ("true".equals(value)) {
                        lastBackAtMs = 0; // handled in JS; next back starts fresh
                    } else {
                        doubleBackOrWarn();
                    }
                }
            });
    }

    private void doubleBackOrWarn() {
        long now = System.currentTimeMillis();
        if (now - lastBackAtMs <= DOUBLE_BACK_WINDOW_MS) {
            lastBackAtMs = 0;
            moveTaskToBack(true);
        } else {
            lastBackAtMs = now;
            // In-app toast to match the UI; native Toast as fallback.
            if (web != null) {
                web.evaluateJavascript(
                    "(function(){try{if(window.toast){toast('Swipe again to exit');return true;}}catch(e){}return false;})()",
                    new ValueCallback<String>() {
                        @Override public void onReceiveValue(String value) {
                            if (!"true".equals(value)) {
                                Toast.makeText(MainActivity.this, "Swipe again to exit", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
            } else {
                Toast.makeText(this, "Swipe again to exit", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
