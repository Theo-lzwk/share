package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/** Loads bundled Weibo emoticons from assets into app filesDir and logs official pack merges. */
public final class EmoticonStore {
    public static final String TAG = "ShareFold";
    public static final String ASSET_DIR = "emoticon_extra";
    public static final String INDEX_FILE = "index.json";
    public static final String STORAGE_DIR = "emoticon_extra";
    public static final String READY_MARKER = ".ready";
    private static final long OFFICIAL_LOG_DEBOUNCE_MS = 300L;

    public static final class Index {
        public final String version;
        public final HashMap<String, String> items;

        public Index(String version, HashMap<String, String> items) {
            this.version = version;
            this.items = items;
        }
    }

    private static volatile HashMap<String, String> resolvedPaths;
    private static final AtomicBoolean initStarted = new AtomicBoolean(false);

    private static final Object officialLock = new Object();
    private static int lastOfficialPackCount = -1;
    private static List<String> lastOfficialPackIds = Collections.emptyList();
    private static Map<?, ?> lastOfficialTable;
    private static Handler mainHandler;
    private static volatile Class<?> cachedPackClass;
    private static Field cachedPackIdField;

    private static final Runnable logOfficialRunnable = new Runnable() {
        @Override public void run() {
            int count;
            List<String> ids;
            Map<?, ?> table;
            synchronized (officialLock) {
                count = lastOfficialPackCount;
                ids = lastOfficialPackIds;
                table = lastOfficialTable;
            }
            int entries = table == null ? 0 : table.size();
            Log.i(TAG, formatOfficialLog(count, ids, entries));
        }
    };

    private EmoticonStore() {}

    public static String path(Context context, String phrase) {
        if (phrase == null || phrase.isEmpty()) return null;
        HashMap<String, String> table = resolvedPaths;
        if (table != null) {
            return table.get(phrase);
        }
        ensureInit(context);
        return null;
    }

    public static String path(String phrase) {
        if (phrase == null || phrase.isEmpty()) return null;
        HashMap<String, String> table = resolvedPaths;
        return table == null ? null : table.get(phrase);
    }

    public static void logOfficialPacks(List<?> packs, Map<?, ?> table) {
        try {
            int count = packs == null ? 0 : packs.size();
            List<String> ids = extractPackIds(packs);
            synchronized (officialLock) {
                lastOfficialPackCount = count;
                lastOfficialPackIds = ids;
                if (table != null) lastOfficialTable = table;
            }
            scheduleOfficialLog();
        } catch (Throwable t) {
            Log.w(TAG, "official emoticon log failed: " + t.getMessage());
        }
    }

    public static void onOfficialMerged(Map<?, ?> table) {
        try {
            synchronized (officialLock) {
                if (table != null) lastOfficialTable = table;
            }
            scheduleOfficialLog();
        } catch (Throwable t) {
            Log.w(TAG, "official emoticon merge log failed: " + t.getMessage());
        }
    }

    public static String formatOfficialLog(int packCount, List<String> packIds, int entryCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("official emoticon packs=").append(packCount).append(" ids=[");
        if (packIds != null) {
            for (int i = 0; i < packIds.size(); i++) {
                if (i > 0) sb.append(',');
                String id = packIds.get(i);
                sb.append(id == null ? "" : id);
            }
        }
        sb.append("] entries=").append(entryCount);
        return sb.toString();
    }

    private static void scheduleOfficialLog() {
        Handler handler;
        synchronized (officialLock) {
            if (mainHandler == null) {
                mainHandler = new Handler(Looper.getMainLooper());
            }
            handler = mainHandler;
        }
        handler.removeCallbacks(logOfficialRunnable);
        handler.postDelayed(logOfficialRunnable, OFFICIAL_LOG_DEBOUNCE_MS);
    }

    private static List<String> extractPackIds(List<?> packs) {
        if (packs == null || packs.isEmpty()) return Collections.emptyList();
        ArrayList<String> ids = new ArrayList<>(packs.size());
        for (int i = 0; i < packs.size(); i++) {
            String id = readPackId(packs.get(i));
            if (id != null && !id.isEmpty()) {
                ids.add(id);
            }
        }
        return ids;
    }

    private static String readPackId(Object pack) {
        if (pack == null) return null;
        try {
            Class<?> type = pack.getClass();
            Field field = cachedPackIdField;
            if (cachedPackClass != type || field == null) {
                field = type.getField("O00000o0");
                cachedPackIdField = field;
                cachedPackClass = type;
            }
            Object value = field.get(pack);
            return value instanceof String ? (String) value : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static void ensureInit(Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        if (!initStarted.compareAndSet(false, true)) return;
        Thread worker = new Thread(new Runnable() {
            @Override public void run() {
                initialize(app);
            }
        }, "ShareFold-EmoticonStore");
        worker.setDaemon(true);
        worker.start();
    }

    private static void initialize(Context app) {
        long startNs = System.nanoTime();
        File tmpDir = null;
        try {
            AssetManager assets = app.getAssets();
            String json = readAssetUtf8(assets, ASSET_DIR + "/" + INDEX_FILE);
            Index index = parseIndex(json);
            if (index == null || !isValidVersion(index.version) || index.items.isEmpty()) {
                Log.w(TAG, "emoticon_extra index invalid or empty");
                return;
            }
            File filesDir = app.getFilesDir();
            if (filesDir == null) {
                Log.w(TAG, "emoticon_extra filesDir unavailable");
                return;
            }
            File baseDir = new File(filesDir, STORAGE_DIR);
            File versionDir = new File(baseDir, index.version);
            Set<String> uniqueFiles = new HashSet<>(index.items.values());
            boolean copied = false;

            if (!isVersionDirComplete(versionDir, uniqueFiles)) {
                if (!baseDir.exists() && !baseDir.mkdirs() && !baseDir.isDirectory()) {
                    Log.w(TAG, "emoticon_extra failed to create base dir");
                    return;
                }
                tmpDir = new File(baseDir, ".tmp-" + index.version + "-" + System.currentTimeMillis());
                deleteRecursively(tmpDir);
                if (!tmpDir.mkdirs()) {
                    Log.w(TAG, "emoticon_extra failed to create temp dir");
                    return;
                }
                byte[] buf = new byte[8192];
                for (String fileName : uniqueFiles) {
                    copyAssetFile(assets, ASSET_DIR + "/" + fileName, new File(tmpDir, fileName), buf);
                }
                writeMarker(new File(tmpDir, READY_MARKER), index.version);
                if (versionDir.exists()) {
                    deleteRecursively(versionDir);
                }
                if (!tmpDir.renameTo(versionDir)) {
                    Log.w(TAG, "emoticon_extra failed to rename temp dir to " + index.version);
                    deleteRecursively(tmpDir);
                    return;
                }
                tmpDir = null;
                copied = true;
            }

            cleanupOtherVersions(baseDir, index.version);
            HashMap<String, String> map = buildResolvedMap(versionDir, index.items);
            resolvedPaths = map;
            long elapsedMs = (System.nanoTime() - startNs) / 1000000L;
            Log.i(TAG, "emoticon_extra ready version=" + index.version
                    + " phrases=" + map.size()
                    + " files=" + uniqueFiles.size()
                    + " copied=" + copied
                    + " ms=" + elapsedMs);
        } catch (Throwable t) {
            if (tmpDir != null) {
                deleteRecursively(tmpDir);
            }
            Log.w(TAG, "emoticon_extra init failed: " + t.getMessage(), t);
        }
    }

    public static boolean isValidVersion(String version) {
        if (version == null || version.isEmpty() || version.length() > 64) return false;
        if (version.charAt(0) == '.') return false;
        for (int i = 0; i < version.length(); i++) {
            char c = version.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_' || c == '-' || c == '.';
            if (!ok) return false;
        }
        return true;
    }

    public static boolean isSafeFileName(String name) {
        if (name == null || name.isEmpty() || name.length() > 128) return false;
        if (name.charAt(0) == '.') return false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '/' || c == '\\' || c == '\0') return false;
        }
        return !name.contains("..");
    }

    public static boolean shouldDeleteVersionEntry(String entryName, String activeVersion) {
        if (entryName == null || entryName.isEmpty()) return false;
        if (activeVersion == null || activeVersion.isEmpty()) return false;
        return !entryName.equals(activeVersion);
    }

    public static boolean isVersionDirComplete(File versionDir, Collection<String> expectedFiles) {
        if (versionDir == null || !versionDir.isDirectory()) return false;
        if (expectedFiles == null || expectedFiles.isEmpty()) return false;
        File marker = new File(versionDir, READY_MARKER);
        if (!marker.isFile()) return false;
        String[] entries = versionDir.list();
        if (entries == null || entries.length < expectedFiles.size()) return false;
        HashSet<String> present = new HashSet<>(entries.length * 2);
        Collections.addAll(present, entries);
        for (String name : expectedFiles) {
            if (!isSafeFileName(name) || !present.contains(name)) {
                return false;
            }
        }
        return true;
    }

    public static HashMap<String, String> buildResolvedMap(File versionDir, Map<String, String> items) {
        HashMap<String, String> result = new HashMap<>(items == null ? 0 : items.size() * 2);
        if (versionDir == null || items == null) return result;
        for (Map.Entry<String, String> entry : items.entrySet()) {
            String phrase = entry.getKey();
            String fileName = entry.getValue();
            if (phrase != null && !phrase.isEmpty() && isSafeFileName(fileName)) {
                result.put(phrase, new File(versionDir, fileName).getAbsolutePath());
            }
        }
        return result;
    }

    public static int cleanupOtherVersions(File baseDir, String activeVersion) {
        if (baseDir == null || !baseDir.isDirectory() || !isValidVersion(activeVersion)) return 0;
        File[] children = baseDir.listFiles();
        if (children == null) return 0;
        int removed = 0;
        for (File child : children) {
            if (shouldDeleteVersionEntry(child.getName(), activeVersion)) {
                if (deleteRecursively(child)) {
                    removed++;
                }
            }
        }
        return removed;
    }

    public static Index parseIndex(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            JsonScanner scanner = new JsonScanner(json);
            scanner.skipWhitespace();
            if (scanner.peek() != '{') return null;
            scanner.pos++;
            String version = null;
            HashMap<String, String> items = null;
            scanner.skipWhitespace();
            if (scanner.peek() == '}') {
                scanner.pos++;
                return null;
            }
            while (true) {
                scanner.skipWhitespace();
                String key = scanner.readString();
                scanner.skipWhitespace();
                scanner.expect(':');
                scanner.skipWhitespace();
                if ("version".equals(key)) {
                    version = scanner.readString();
                } else if ("items".equals(key)) {
                    items = scanner.readStringMap();
                } else {
                    scanner.skipValue();
                }
                scanner.skipWhitespace();
                int next = scanner.peek();
                if (next == ',') {
                    scanner.pos++;
                } else if (next == '}') {
                    scanner.pos++;
                    break;
                } else {
                    return null;
                }
            }
            scanner.skipWhitespace();
            if (scanner.pos != scanner.len) return null;
            if (!isValidVersion(version) || items == null || items.isEmpty()) return null;
            return new Index(version, items);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static String readAssetUtf8(AssetManager assets, String assetPath) throws IOException {
        try (InputStream in = assets.open(assetPath);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static void copyAssetFile(AssetManager assets, String assetPath, File dst, byte[] buf)
            throws IOException {
        long total = 0;
        try (InputStream in = assets.open(assetPath);
             FileOutputStream out = new FileOutputStream(dst)) {
            int n;
            while ((n = in.read(buf)) >= 0) {
                out.write(buf, 0, n);
                total += n;
            }
        }
        if (total <= 0) {
            throw new IOException("empty asset file: " + assetPath);
        }
    }

    private static void writeMarker(File marker, String version) throws IOException {
        try (FileOutputStream out = new FileOutputStream(marker)) {
            out.write(version.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static boolean deleteRecursively(File target) {
        if (target == null || !target.exists()) return true;
        if (target.isDirectory()) {
            File[] children = target.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        return target.delete();
    }

    private static final class JsonScanner {
        final String s;
        final int len;
        int pos;

        JsonScanner(String s) {
            this.s = s;
            this.len = s.length();
            if (len > 0 && s.charAt(0) == '\ufeff') {
                this.pos = 1;
            }
        }

        int peek() {
            return pos < len ? s.charAt(pos) : -1;
        }

        void skipWhitespace() {
            while (pos < len) {
                char c = s.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        void expect(char expected) {
            if (pos >= len || s.charAt(pos) != expected) {
                throw new IllegalArgumentException("expected " + expected);
            }
            pos++;
        }

        String readString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < len) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= len) throw new IllegalArgumentException("truncated escape");
                    char esc = s.charAt(pos++);
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (pos + 4 > len) throw new IllegalArgumentException("truncated unicode");
                            int code = 0;
                            for (int i = 0; i < 4; i++) {
                                int d = Character.digit(s.charAt(pos++), 16);
                                if (d < 0) throw new IllegalArgumentException("bad unicode hex");
                                code = (code << 4) | d;
                            }
                            sb.append((char) code);
                            break;
                        default:
                            throw new IllegalArgumentException("bad escape: " + esc);
                    }
                } else if (c < 0x20) {
                    throw new IllegalArgumentException("unescaped control char");
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("unterminated string");
        }

        HashMap<String, String> readStringMap() {
            expect('{');
            HashMap<String, String> map = new HashMap<>(2048);
            skipWhitespace();
            if (peek() == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = readString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                String val = readString();
                if (key.isEmpty() || !isSafeFileName(val)) {
                    throw new IllegalArgumentException("unsafe item entry");
                }
                map.put(key, val);
                skipWhitespace();
                int next = peek();
                if (next == ',') {
                    pos++;
                } else if (next == '}') {
                    pos++;
                    return map;
                } else {
                    throw new IllegalArgumentException("bad items object");
                }
            }
        }

        void skipValue() {
            skipWhitespace();
            int c = peek();
            if (c == '"') {
                readString();
            } else if (c == '{') {
                pos++;
                skipWhitespace();
                if (peek() == '}') {
                    pos++;
                    return;
                }
                while (true) {
                    skipWhitespace();
                    readString();
                    skipWhitespace();
                    expect(':');
                    skipValue();
                    skipWhitespace();
                    int next = peek();
                    if (next == ',') {
                        pos++;
                    } else if (next == '}') {
                        pos++;
                        return;
                    } else {
                        throw new IllegalArgumentException("bad nested object");
                    }
                }
            } else if (c == '[') {
                pos++;
                skipWhitespace();
                if (peek() == ']') {
                    pos++;
                    return;
                }
                while (true) {
                    skipValue();
                    skipWhitespace();
                    int next = peek();
                    if (next == ',') {
                        pos++;
                    } else if (next == ']') {
                        pos++;
                        return;
                    } else {
                        throw new IllegalArgumentException("bad array");
                    }
                }
            } else if (c == 't' && s.startsWith("true", pos)) {
                pos += 4;
            } else if (c == 'f' && s.startsWith("false", pos)) {
                pos += 5;
            } else if (c == 'n' && s.startsWith("null", pos)) {
                pos += 4;
            } else if (c == '-' || (c >= '0' && c <= '9')) {
                skipNumber();
            } else {
                throw new IllegalArgumentException("unexpected token");
            }
        }

        void skipNumber() {
            int start = pos;
            if (pos < len && s.charAt(pos) == '-') pos++;
            boolean hasDigits = false;
            while (pos < len && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') {
                pos++;
                hasDigits = true;
            }
            if (!hasDigits) throw new IllegalArgumentException("bad number");
            if (pos < len && s.charAt(pos) == '.') {
                pos++;
                boolean frac = false;
                while (pos < len && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') {
                    pos++;
                    frac = true;
                }
                if (!frac) throw new IllegalArgumentException("bad fraction");
            }
            if (pos < len && (s.charAt(pos) == 'e' || s.charAt(pos) == 'E')) {
                pos++;
                if (pos < len && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) pos++;
                boolean exp = false;
                while (pos < len && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') {
                    pos++;
                    exp = true;
                }
                if (!exp) throw new IllegalArgumentException("bad exponent");
            }
            if (pos == start) throw new IllegalArgumentException("empty number");
        }
    }
}
