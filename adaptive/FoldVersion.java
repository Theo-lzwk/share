package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class FoldVersion {
    public static final String ASSET_NAME = "foldable_version.txt";
    public static final String RELEASES_URL = "https://github.com/Theo-lzwk/share/releases";
    private static final String DEFAULT_VERSION = "3.9.6";

    private FoldVersion() {}

    public static String parseLabel(String rawLine, String fallbackVersion) {
        String cleaned = cleanLine(rawLine);
        if (!cleaned.isEmpty()) return cleaned;
        String fallback = cleanLine(fallbackVersion);
        return fallback.isEmpty() ? DEFAULT_VERSION : fallback;
    }

    private static String cleanLine(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        if (!trimmed.isEmpty() && trimmed.charAt(0) == '\ufeff') {
            trimmed = trimmed.substring(1).trim();
        }
        return trimmed;
    }

    public static String label(Context context) {
        String fallback = packageVersion(context);
        if (context == null) return parseLabel(null, fallback);
        String firstLine = null;
        try (InputStream in = context.getAssets().open(ASSET_NAME);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            firstLine = reader.readLine();
        } catch (Throwable ignored) {
        }
        return parseLabel(firstLine, fallback);
    }

    private static String packageVersion(Context context) {
        if (context == null) return DEFAULT_VERSION;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            if (info != null && info.versionName != null) return info.versionName;
        } catch (Throwable ignored) {
        }
        return DEFAULT_VERSION;
    }

    public static void openReleases(Context context) {
        if (context == null) return;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES_URL));
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(context, "\u672a\u627e\u5230\u53ef\u6253\u5f00\u7f51\u9875\u7684\u6d4f\u89c8\u5668\u5e94\u7528", Toast.LENGTH_SHORT).show();
        }
    }
}
