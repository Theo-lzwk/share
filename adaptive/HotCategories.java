package com.hengye.share.ui.adaptive;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** Removes the synthetic discovery tab from persisted cache and repairs corrupted leading entries. */
public final class HotCategories {
    public static final String DISCOVERY_GID = "-100";
    public static final String DISCOVERY_CONTAINER_ID = "231619";
    public static final String TITLE_RECOMMEND = "\u63a8\u8350";
    public static final String TITLE_HOT = "\u70ed\u95e8";

    public interface Accessor<T> {
        String gid(T item);
        String containerId(T item);
        String title(T item);
    }

    private static volatile Class<?> cachedClass;
    private static Field gidField;
    private static Field containerIdField;
    private static Field titleField;

    private static final Accessor<Object> REFLECTIVE = new Accessor<Object>() {
        @Override public String gid(Object item) { return readField(item, 0); }
        @Override public String containerId(Object item) { return readField(item, 1); }
        @Override public String title(Object item) { return readField(item, 2); }
    };

    private HotCategories() {}

    public static boolean isVirtualDiscovery(String gid, String containerId) {
        return DISCOVERY_GID.equals(gid) || DISCOVERY_CONTAINER_ID.equals(containerId);
    }

    public static boolean isLeadingDefault(String title) {
        return TITLE_RECOMMEND.equals(title) || TITLE_HOT.equals(title);
    }

    public static boolean sanitizeLoaded(List<?> items) {
        return sanitizeLoaded(items, REFLECTIVE);
    }

    public static <T> boolean sanitizeLoaded(List<T> items, Accessor<? super T> accessor) {
        if (items == null || items.isEmpty() || accessor == null) return false;
        boolean changed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            T item = items.get(i);
            if (item == null || isVirtualDiscovery(accessor.gid(item), accessor.containerId(item))) {
                items.remove(i);
                changed = true;
            }
        }
        while (items.size() > 1
                && isLeadingDefault(accessor.title(items.get(0)))
                && isLeadingDefault(accessor.title(items.get(1)))) {
            items.remove(1);
            changed = true;
        }
        return changed;
    }

    public static ArrayList<Object> forSave(List<?> items) {
        return forSave(items, REFLECTIVE);
    }

    public static <T> ArrayList<T> forSave(List<? extends T> items, Accessor<? super T> accessor) {
        ArrayList<T> copy = new ArrayList<>();
        if (items == null) return copy;
        copy.addAll(items);
        sanitizeLoaded(copy, accessor);
        return copy;
    }

    private static String readField(Object item, int index) {
        if (item == null) return null;
        try {
            Class<?> type = item.getClass();
            if (cachedClass != type) {
                gidField = type.getField("O00000Oo");
                containerIdField = type.getField("O0000OOo");
                titleField = type.getField("O00000o");
                cachedClass = type;
            }
            Field target = index == 0 ? gidField : (index == 1 ? containerIdField : titleField);
            Object value = target == null ? null : target.get(item);
            return value instanceof String ? (String) value : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
