package com.hengye.share.ui.adaptive;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import org.xmlpull.v1.XmlPullParserException;

public final class SettingsSearch {
    private static final String TAG = "SettingsSearch";
    private static final String ANDROID = "http://schemas.android.com/apk/res/android";
    private static final String FOLD = "com.hengye.share.ui.adaptive.FoldSettingsFragment";
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    // Xb.1.smali, O00000o0(Preference). Resource-backed keys use their stable XML identity.
    private enum Page {
        BASIC("@string/arv", "i", "Tb"), TRAFFIC("@string/arx", "j", "Wb"),
        SOUND("@string/as5", "p", "vc"), NOTIFICATIONS("@string/arz", "l", "mc"),
        PRIVACY("@string/as0", "m", "nc"), READING("@string/as1", "n", "rc"),
        WEIBO("@string/as6", "q", "zc"), LAYOUT("@string/ary", "k", "gc"),
        FOLDABLE("fold_display_settings", "fold_settings", FOLD),
        LAB("Share_Lab", "o", "tc"), ABOUT("@string/art", "h", "Mb");

        final String key, xml, fragment;
        Page(String key, String xml, String fragment) {
            this.key = key;
            this.xml = xml;
            this.fragment = fragment;
        }
        static Page fromHomeKey(String key) {
            for (Page page : values()) if (page.key.equals(key)) return page;
            return null;
        }
    }

    public static final int HIDDEN_RULE_SOURCES = 22;
    private enum Visibility { NEVER, ALWAYS, BEFORE_O, FROM_O, FROM_Q, RECENT_VISITS }

    // All eight source methods are O000000o(Bundle,String). Rules are scoped to their XML.
    private static Visibility visibility(String xml, String key) {
        switch (xml + "/" + key) {
            // Xb.1.smali
            case "g/Share_Advanced":
            case "g/@string/as3":
            // Mb.1.smali
            case "h/download_update_auto":
            case "h/check_update":
            // gc.3.smali
            case "k/navigation_position":
            case "k/navigation_hide_on_scroll":
            case "k/flat_status_bar":
            case "k/navigation_theme_color":
            case "k/hide_hot_tab":
            // mc.3.smali
            case "l/remind_by_lights":
            // tc.1.smali
            case "o/navigation_anim":
            // zc.smali
            case "q/show_status_card":
            case "q/show_status_card_divider":
            case "q/show_status_space": return Visibility.NEVER;
            // nc.3.smali: _b.O000oOoO() reads hide_often_visit (default false).
            case "m/recently_visit": return Visibility.RECENT_VISITS;
            // mc.3.smali
            case "l/notify_open":
            case "l/remind_by_vibration": return Visibility.BEFORE_O;
            case "l/notify_oreo": return Visibility.FROM_O;
            // vc.1.smali
            case "p/vibration_on": return Visibility.BEFORE_O;
            case "p/ringtone_notify_oreo": return Visibility.FROM_O;
            // tc.1.smali: both start with app:on="false"; these calls pass true.
            case "o/webview_night": return Visibility.FROM_Q;
            case "o/new_dm_2_mode": return Visibility.ALWAYS;
            default: return Visibility.ALWAYS;
        }
    }

    public static boolean isVisible(String xml, String key, int sdk, boolean hideOftenVisit) {
        switch (visibility(xml, key)) {
            case NEVER: return false;
            case BEFORE_O: return sdk < 26;
            case FROM_O: return sdk >= 26;
            case FROM_Q: return sdk >= 29;
            case RECENT_VISITS: return !hideOftenVisit;
            default: return true;
        }
    }

    public static boolean matches(String title, String input) {
        if (title == null || input == null) return false;
        String query = input.trim().toLowerCase(Locale.ROOT);
        return !query.isEmpty() && title.toLowerCase(Locale.ROOT).contains(query);
    }

    public static String location(String page, String category) {
        if (category.isEmpty()) return page;
        return page.isEmpty() ? category : page + " · " + category;
    }

    static final class Entry {
        final String xml, key, title, location, category, fragment, pageTitle;
        final boolean home;

        Entry(String xml, String key, String title, String location, String category, Page page, String pageTitle) {
            this.xml = xml;
            this.key = key;
            this.title = title;
            this.location = location;
            this.category = category == null ? "" : category;
            this.fragment = page == null ? null : page.fragment;
            this.pageTitle = pageTitle;
            this.home = "g".equals(xml);
        }
    }

    public static final class Row {
        public final boolean header;
        public final String group;
        public final String title;
        public final String subtitle;
        final Entry entry;

        private Row(boolean header, String group, String title, String subtitle, Entry entry) {
            this.header = header;
            this.group = group == null ? "" : group;
            this.title = title == null ? "" : title;
            this.subtitle = subtitle == null ? "" : subtitle;
            this.entry = entry;
        }

        public static Row header(String group) {
            return new Row(true, group, group, "", null);
        }

        public static Row item(String group, String title, String subtitle) {
            return new Row(false, group, title, subtitle, null);
        }

        static Row of(Entry entry) {
            return new Row(false, entry.pageTitle, entry.title, entry.category, entry);
        }
    }

    public static List<Row> groupRows(List<Row> matches, List<String> groupOrder) {
        List<Row> result = new ArrayList<>();
        if (matches == null || matches.isEmpty()) return result;
        HashMap<String, List<Row>> buckets = new HashMap<>();
        List<String> extras = new ArrayList<>();
        for (Row item : matches) {
            if (item == null || item.header) continue;
            String group = item.group;
            List<Row> bucket = buckets.get(group);
            if (bucket == null) {
                bucket = new ArrayList<>();
                buckets.put(group, bucket);
                if (groupOrder == null || !groupOrder.contains(group)) extras.add(group);
            }
            bucket.add(item);
        }
        if (groupOrder != null) {
            for (String group : groupOrder) {
                List<Row> bucket = buckets.remove(group);
                if (bucket == null || bucket.isEmpty()) continue;
                result.add(Row.header(group));
                result.addAll(bucket);
            }
        }
        for (String group : extras) {
            List<Row> bucket = buckets.remove(group);
            if (bucket == null || bucket.isEmpty()) continue;
            result.add(Row.header(group));
            result.addAll(bucket);
        }
        return result;
    }

    // Only immutable XML metadata is shared. Re-evaluate mutable visibility for each result set.
    private static String cachedLanguage;
    private static List<Entry> cachedEntries;
    private static List<String> cachedGroupOrder;

    private static List<Entry> index(Activity activity) {
        Resources res = activity.getResources();
        String language;
        if (Build.VERSION.SDK_INT >= 24) {
            language = res.getConfiguration().getLocales().toLanguageTags();
        } else {
            Locale locale = res.getConfiguration().locale;
            language = locale == null ? "" : locale.toLanguageTag();
        }
        if (language.equals(cachedLanguage) && cachedEntries != null) return cachedEntries;
        long start = SystemClock.uptimeMillis();
        int homeTitleId = res.getIdentifier("as2", "string", activity.getPackageName());
        String homeTitle = homeTitleId != 0 ? res.getString(homeTitleId) : "设置";
        List<Entry> entries = new ArrayList<>();
        List<String> groupOrder = new ArrayList<>();
        HashMap<Page, String> names = new HashMap<>();
        readPage(activity, null, homeTitle, entries, names, groupOrder);
        for (Page page : Page.values()) {
            String name = names.get(page);
            if (name != null) readPage(activity, page, name, entries, names, groupOrder);
            else Log.w(TAG, "Missing home route for " + page.xml);
        }
        cachedEntries = entries;
        cachedGroupOrder = groupOrder;
        cachedLanguage = language;
        Log.i(TAG, "Indexed " + entries.size() + " settings in " + (SystemClock.uptimeMillis() - start) + " ms");
        return entries;
    }

    private static String attribute(Resources res, XmlResourceParser xml, String name) {
        int id = xml.getAttributeResourceValue(ANDROID, name, 0);
        if (id != 0) return res.getString(id);
        String value = xml.getAttributeValue(ANDROID, name);
        return value == null ? "" : value;
    }

    private static void readPage(Activity activity, Page page, String pageTitle, List<Entry> entries,
                                 HashMap<Page, String> names, List<String> groupOrder) {
        String xmlName = page == null ? "g" : page.xml;
        Resources res = activity.getResources();
        int id = res.getIdentifier(xmlName, "xml", activity.getPackageName());
        try (XmlResourceParser xml = res.getXml(id)) {
            String category = "";
            int categoryDepth = -1;
            for (int event = xml.next(); event != XmlResourceParser.END_DOCUMENT; event = xml.next()) {
                if (event == XmlResourceParser.END_TAG && xml.getDepth() == categoryDepth) {
                    category = "";
                    categoryDepth = -1;
                }
                if (event != XmlResourceParser.START_TAG || xml.getDepth() == 1) continue;
                String title = attribute(res, xml, "title");
                if (title.isEmpty()) continue;
                int keyId = xml.getAttributeResourceValue(ANDROID, "key", 0);
                String key = keyId == 0 ? attribute(res, xml, "key") : "@string/" + res.getResourceEntryName(keyId);
                boolean heading = xml.getName().endsWith("PreferenceCategory");
                Page destination = page == null ? Page.fromHomeKey(key) : page;
                if (page == null && destination != null) names.put(destination, title);
                if (!isVisible(xmlName, key, Build.VERSION.SDK_INT, false)) continue;
                if (page == null && !groupOrder.contains(title)) groupOrder.add(title);
                String path = page == null ? (heading ? pageTitle : location("", category))
                        : location(pageTitle, category);
                String subCategory = page == null ? "" : category;
                entries.add(new Entry(xmlName, key, title, path, subCategory, destination,
                        page == null ? title : pageTitle));
                if (heading) {
                    category = title;
                    categoryDepth = xml.getDepth();
                }
            }
        } catch (IOException | XmlPullParserException | RuntimeException failure) {
            Log.w(TAG, "Cannot index settings XML " + xmlName, failure);
        }
    }

    final LinearLayout capsule;
    final FrameLayout results;
    private final SettingsSheet sheet;
    private final Activity activity;
    private final EditText input;
    private final ImageView clear;
    private final ListView list;
    private final TextView empty;
    private final GradientDrawable background = new GradientDrawable();
    private final SettingsSheet.HeaderIconDrawable magnifier, cross;
    private final List<Row> displayRows = new ArrayList<>();
    private final Rows rows = new Rows();
    private SharedPreferences preferences;
    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceListener = (prefs, key) -> {
        // Post so gc.onSharedPreferenceChanged clears oOoOO000 cache before _b.O000oOoO() is re-read.
        if ((key == null || "hide_often_visit".equals(key)) && searching()) postFilter();
    };

    private void postFilter() {
        capsule.post(this::filter);
    }

    SettingsSearch(Activity activity, SettingsSheet sheet) {
        this.activity = activity;
        this.sheet = sheet;
        try {
            preferences = activity.getSharedPreferences(activity.getPackageName() + "_preferences", Context.MODE_PRIVATE);
            preferences.registerOnSharedPreferenceChangeListener(preferenceListener);
        } catch (RuntimeException failure) {
            Log.w(TAG, "Cannot observe preferences", failure);
        }
        float density = activity.getResources().getDisplayMetrics().density;
        capsule = new LinearLayout(activity);
        capsule.setGravity(Gravity.CENTER_VERTICAL);
        capsule.setPadding(dp(16), 0, dp(4), 0);
        capsule.setBackground(background);
        background.setCornerRadius(dp(SearchLayout.BAR_HEIGHT_DP) / 2f);
        input = new EditText(activity);
        input.setSingleLine(true);
        input.setGravity(Gravity.CENTER_VERTICAL);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_FLAG_NO_FULLSCREEN);
        input.setBackground(null);
        input.setPadding(0, 0, dp(8), 0);
        input.setTextSize(16);
        input.setHint("搜索设置");
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                return true;
            }
            return false;
        });
        magnifier = new SettingsSheet.HeaderIconDrawable(SettingsSheet.HeaderIconDrawable.SEARCH, density);
        input.setCompoundDrawablesRelativeWithIntrinsicBounds(magnifier, null, null, null);
        input.setCompoundDrawablePadding(dp(8));
        capsule.addView(input, new LinearLayout.LayoutParams(0, MATCH, 1f));
        capsule.setOnClickListener(v -> {
            input.requestFocus();
            keyboard().showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        });
        clear = new ImageView(activity);
        cross = new SettingsSheet.HeaderIconDrawable(SettingsSheet.HeaderIconDrawable.CLEAR, density);
        clear.setImageDrawable(cross);
        clear.setScaleType(ImageView.ScaleType.CENTER);
        clear.setContentDescription("清除");
        clear.setVisibility(View.GONE);
        clear.setOnClickListener(v -> clear());
        capsule.addView(clear, new LinearLayout.LayoutParams(dp(40), dp(40)));

        results = new FrameLayout(activity);
        list = new ListView(activity);
        list.setDivider(null);
        list.setClipToPadding(false);
        list.setAdapter(rows);
        results.addView(list, new FrameLayout.LayoutParams(MATCH, MATCH));
        empty = new TextView(activity);
        empty.setGravity(Gravity.CENTER);
        empty.setText("没有找到相关设置");
        results.addView(empty, new FrameLayout.LayoutParams(MATCH, MATCH));
        list.setEmptyView(empty);
        list.setOnItemClickListener((parent, row, position, id) -> {
            Row item = rows.getItem(position);
            if (item == null || item.header || item.entry == null) return;
            hideKeyboard();
            sheet.openSearchResult(item.entry);
        });
        results.setVisibility(View.GONE);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private int dp(int value) { return AdaptiveWindow.dp(capsule, value); }
    String text() { return input.getText().toString(); }
    boolean searching() { return !text().trim().isEmpty(); }
    void clear() { input.setText(""); }
    void restore(String text) { if (text != null) input.setText(text); }

    private InputMethodManager keyboard() {
        return (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
    }

    void hideKeyboard() {
        if (input.hasFocus()) {
            InputMethodManager imm = keyboard();
            if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
            input.clearFocus();
        }
    }

    private boolean isHideOftenVisit() {
        try {
            Class<?> prefs = Class.forName("_b", false, activity.getClassLoader());
            Object result = prefs.getMethod("O000oOoO").invoke(null);
            if (result instanceof Boolean) return (Boolean) result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w(TAG, "Cannot resolve recent visits visibility via _b.O000oOoO()", failure);
        }
        // Fail closed: hide the item when runtime state cannot be verified.
        return true;
    }

    private void filter() {
        String query = text();
        displayRows.clear();
        if (!query.trim().isEmpty()) {
            boolean hideVisits = isHideOftenVisit();
            List<Row> matched = new ArrayList<>();
            for (Entry entry : index(activity)) {
                if (matches(entry.title, query) && isVisible(entry.xml, entry.key, Build.VERSION.SDK_INT, hideVisits))
                    matched.add(Row.of(entry));
            }
            displayRows.addAll(groupRows(matched, cachedGroupOrder));
        }
        clear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
        rows.notifyDataSetChanged();
        list.setSelection(0);
        sheet.showSearchResults(searching());
    }

    void bottomInset(int bottom) {
        if (list.getPaddingBottom() == bottom) return;
        list.setPadding(0, 0, 0, bottom);
        empty.setPadding(0, 0, 0, bottom);
    }

    void refreshBarPalette() {
        background.setColor(BarColors.raised());
        input.setTextColor(BarColors.foreground());
        int secondary = BarColors.secondary();
        input.setHintTextColor(secondary);
        magnifier.setInk(secondary);
        cross.setInk(secondary);
        empty.setTextColor(secondary);
        int ripple = BarColors.accentWithAlpha(BarColors.foreground(), 0x20);
        list.setSelector(new RippleDrawable(ColorStateList.valueOf(ripple), null, new ColorDrawable(Color.WHITE)));
        clear.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), null, null));
        rows.notifyDataSetChanged();
        if (highlight != null) {
            int alpha = highlight.getAlpha();
            highlight.setColor(BarColors.accent());
            highlight.setAlpha(alpha);
        }
    }

    private final class Rows extends BaseAdapter {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_ITEM = 1;

        @Override public int getCount() { return displayRows.size(); }
        @Override public Row getItem(int position) {
            return position >= 0 && position < displayRows.size() ? displayRows.get(position) : null;
        }
        @Override public long getItemId(int position) { return position; }
        @Override public int getViewTypeCount() { return 2; }
        @Override public int getItemViewType(int position) {
            return displayRows.get(position).header ? TYPE_HEADER : TYPE_ITEM;
        }
        @Override public boolean areAllItemsEnabled() { return false; }
        @Override public boolean isEnabled(int position) {
            return position >= 0 && position < displayRows.size() && !displayRows.get(position).header;
        }
        @Override public View getView(int position, View reusable, ViewGroup parent) {
            Row item = displayRows.get(position);
            if (item.header) {
                TextView header = reusable instanceof TextView ? (TextView) reusable : new TextView(activity);
                header.setText(item.title);
                header.setTextColor(BarColors.accent());
                header.setTextSize(13);
                header.setTypeface(Typeface.DEFAULT_BOLD);
                header.setPadding(dp(16), dp(position == 0 ? 12 : 20), dp(16), dp(4));
                header.setClickable(false);
                header.setFocusable(false);
                return header;
            }
            LinearLayout row = reusable instanceof LinearLayout ? (LinearLayout) reusable : null;
            if (row == null) {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dp(56));
                row.setPadding(dp(16), dp(10), dp(16), dp(10));
                row.addView(new TextView(activity), MATCH, WRAP);
                row.addView(new TextView(activity), MATCH, WRAP);
            }
            TextView title = (TextView) row.getChildAt(0);
            TextView path = (TextView) row.getChildAt(1);
            title.setText(item.title);
            title.setTextColor(BarColors.foreground());
            title.setTextSize(16);
            if (item.subtitle.isEmpty()) {
                path.setVisibility(View.GONE);
            } else {
                path.setText(item.subtitle);
                path.setTextColor(BarColors.secondary());
                path.setTextSize(13);
                path.setVisibility(View.VISIBLE);
            }
            return row;
        }
    }

    private static final int MAX_SCROLL_STEPS = 30;
    private int generation;
    private ColorDrawable highlight;
    private ValueAnimator fade;

    void cancelLocation() {
        generation++;
        if (fade != null) fade.cancel();
    }

    void destroy() {
        cancelLocation();
        if (preferences != null) preferences.unregisterOnSharedPreferenceChangeListener(preferenceListener);
    }

    void locate(FrameLayout container, String title, View ignoreChild) {
        cancelLocation();
        int request = generation;
        long deadline = SystemClock.uptimeMillis() + 1000;
        // Post behind the host's Fragment transaction; recheck layout after each scroll step.
        container.post(new Runnable() {
            boolean scannedFromTop;
            int steps;

            @Override public void run() {
                if (request != generation || !container.isAttachedToWindow()) return;
                try {
                    if (SystemClock.uptimeMillis() < deadline && steps < MAX_SCROLL_STEPS) {
                        View currentChild = container.getChildCount() > 0
                                ? container.getChildAt(container.getChildCount() - 1) : null;
                        if (currentChild == null || currentChild == ignoreChild) {
                            container.postOnAnimation(this);
                            return;
                        }
                        ViewGroup recycler = findRecycler(currentChild);
                        if (recycler == null || recycler.getHeight() == 0 || recycler.getChildCount() == 0
                                || container.isLayoutRequested()) {
                            container.postOnAnimation(this);
                            return;
                        }
                        ViewGroup scroll = scrollParent(recycler, container);
                        if (scroll.getHeight() == 0) {
                            container.postOnAnimation(this);
                            return;
                        }
                        for (int i = 0; i < recycler.getChildCount(); i++) {
                            View row = recycler.getChildAt(i);
                            if (!hasTitle(row, title)) continue;
                            Rect bounds = new Rect(0, 0, row.getWidth(), row.getHeight());
                            scroll.offsetDescendantRectToMyCoords(row, bounds);
                            int targetTop = scroll.getHeight() / 3;
                            if (scroll != recycler) {
                                scroll.scrollTo(0, Math.max(0, bounds.top - targetTop));
                            } else {
                                int delta = bounds.top - scroll.getScrollY() - targetTop;
                                scroll.scrollBy(0, delta);
                            }
                            // RecyclerView may detach/reuse the row while aligning it.
                            if (row.getParent() == recycler && hasTitle(row, title)) flash(row, title);
                            else {
                                steps++;
                                container.postOnAnimation(this);
                            }
                            return;
                        }
                        if (!scannedFromTop && scroll.canScrollVertically(-1)) {
                            if (scroll != recycler) scroll.scrollTo(0, 0);
                            else scroll.scrollBy(0, -1000000);
                        } else if (scroll.canScrollVertically(1)) {
                            scroll.scrollBy(0, Math.max(1, scroll.getHeight() * 4 / 5));
                        } else {
                            Log.w(TAG, "Setting row missing: " + title);
                            return;
                        }
                        scannedFromTop = true;
                        steps++;
                        container.postOnAnimation(this);
                        return;
                    }
                    Log.w(TAG, "Setting row timed out: " + title);
                } catch (RuntimeException failure) {
                    Log.w(TAG, "Cannot locate setting row: " + title, failure);
                }
            }
        });
    }

    private static boolean hasTitle(View row, String title) {
        View label = row.findViewById(android.R.id.title);
        return label instanceof TextView && title.contentEquals(((TextView) label).getText());
    }

    private static boolean isType(View view, String name) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass())
            if (type.getName().equals(name)) return true;
        return false;
    }

    private static ViewGroup findRecycler(View view) {
        if (!(view instanceof ViewGroup) || view.getVisibility() != View.VISIBLE) return null;
        ViewGroup group = (ViewGroup) view;
        if (isType(group, "androidx.recyclerview.widget.RecyclerView")) return group;
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            ViewGroup list = findRecycler(group.getChildAt(i));
            if (list != null) return list;
        }
        return null;
    }

    private static ViewGroup scrollParent(ViewGroup list, ViewGroup container) {
        for (ViewParent p = list.getParent(); p instanceof ViewGroup && p != container; p = p.getParent())
            if (isType((View) p, "androidx.core.widget.NestedScrollView")) return (ViewGroup) p;
        return list;
    }

    private void flash(View row, String title) {
        ColorDrawable tint = new ColorDrawable(BarColors.accent());
        tint.setBounds(0, 0, row.getWidth(), row.getHeight());
        tint.setAlpha(77);
        highlight = tint;
        row.getOverlay().add(tint);
        ValueAnimator animation = ValueAnimator.ofInt(77, 0);
        fade = animation;
        View.OnAttachStateChangeListener detach = new View.OnAttachStateChangeListener() {
            public void onViewAttachedToWindow(View v) {}
            public void onViewDetachedFromWindow(View v) { animation.cancel(); }
        };
        row.addOnAttachStateChangeListener(detach);
        animation.addUpdateListener(value -> {
            if (hasTitle(row, title)) {
                tint.setBounds(0, 0, row.getWidth(), row.getHeight());
                tint.setAlpha((int) value.getAnimatedValue());
            } else {
                animation.cancel();
            }
        });
        animation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator ended) {
                row.getOverlay().remove(tint);
                row.removeOnAttachStateChangeListener(detach);
                if (fade == ended) {
                    fade = null;
                    highlight = null;
                }
            }
        });
        animation.setDuration(900).start();
    }
}
