package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;

/** Moves Sm's network search into its own copy of the shared search bar. */
public final class AtUserSearch {
    private static final int SEARCH_BAR_ID = 0x7f0a057d; // search_bar
    private static final int AVATARS_ID = 0x7f0a0536; // a9e
    private static final int SEARCH_ICON_ID = 0x7f0a027f; // ql
    private static final int INPUT_ID = 0x7f0a0210; // nk
    private static final int DIVIDER_ID = 0x7f0a0582; // aag
    private static final int NETWORK_SEARCH_LABEL_ID = 0x7f120289; // qu

    private AtUserSearch() {}

    public static View install(View root, View.OnClickListener networkSearch) {
        try {
            if (root == null) return null;
            View barView = root.findViewById(SEARCH_BAR_ID);
            if (!(barView instanceof FrameLayout) || barView.getParent() != root) return null;
            FrameLayout bar = (FrameLayout) barView;
            View avatars = bar.findViewById(AVATARS_ID);
            View icon = bar.findViewById(SEARCH_ICON_ID);
            View inputView = bar.findViewById(INPUT_ID);
            View divider = bar.findViewById(DIVIDER_ID);
            if (!AdaptiveWindow.isClass(avatars, AdaptiveWindow.CLASS_RECYCLER_VIEW)
                    || !(avatars.getParent() instanceof FrameLayout)
                    || !(icon instanceof ImageButton) || !(inputView instanceof EditText) || divider == null) {
                return null;
            }
            FrameLayout background = (FrameLayout) avatars.getParent();
            if (background.getParent() != bar || icon.getParent() != background
                    || divider.getParent() != background || inputView.getParent() != bar) return null;

            EditText input = (EditText) inputView;
            ViewGroup.LayoutParams backgroundParams = background.getLayoutParams();
            ViewGroup.LayoutParams avatarParams = avatars.getLayoutParams();
            ViewGroup.LayoutParams iconParams = icon.getLayoutParams();
            ViewGroup.LayoutParams inputParams = input.getLayoutParams();
            if (backgroundParams == null || avatarParams == null || iconParams == null || inputParams == null) return null;
            int avatarIndex = background.indexOfChild(avatars);
            int iconIndex = background.indexOfChild(icon);
            int inputIndex = bar.indexOfChild(input);
            if (avatarIndex < 0 || avatarIndex >= iconIndex || inputIndex < 0) return null;

            SearchRow row = new SearchRow(bar.getContext(), avatars, icon, input);
            row.button.setOnClickListener(networkSearch);
            row.button.setVisibility(input.length() != 0 ? View.VISIBLE : View.GONE);
            try {
                background.removeView(avatars);
                background.removeView(icon);
                bar.removeView(input);
                row.addView(avatars);
                row.addView(icon);
                row.addView(input);
                row.addView(row.button);
                background.setLayoutParams(new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                bar.addView(row, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return row.button;
            } catch (RuntimeException ignored) {
                bar.removeView(row);
                background.setLayoutParams(backgroundParams);
                restoreChild(row, background, avatars, avatarIndex, avatarParams);
                restoreChild(row, background, icon, iconIndex, iconParams);
                restoreChild(row, bar, input, inputIndex, inputParams);
                return null;
            }
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static void restoreChild(ViewGroup row, ViewGroup parent, View child,
            int index, ViewGroup.LayoutParams params) {
        if (child.getParent() == row) row.removeView(child);
        if (child.getParent() == null) parent.addView(child, index, params);
    }

    private static final class SearchRow extends ViewGroup {
        private final View avatars;
        private final View icon;
        private final EditText input;
        private final Button button;
        private final int avatarHeight;
        private final int iconWidth;
        private final int iconHeight;
        private final ViewTreeObserver.OnPreDrawListener clearLegacyOffset;

        SearchRow(Context context, View avatars, View icon, EditText input) {
            super(context);
            this.avatars = avatars;
            this.icon = icon;
            this.input = input;
            avatarHeight = avatars.getLayoutParams().height;
            iconWidth = icon.getLayoutParams().width;
            iconHeight = icon.getLayoutParams().height;
            // Lan still animates translationX for its original overlay. The row now owns spacing.
            clearLegacyOffset = () -> {
                if (input.getTranslationX() != 0f) input.setTranslationX(0f);
                return true;
            };

            button = new Button(context);
            button.setText(NETWORK_SEARCH_LABEL_ID);
            button.setTextColor(input.getTextColors());
            button.setTextSize(14);
            button.setAllCaps(false);
            button.setSingleLine(true);
            button.setEllipsize(TextUtils.TruncateAt.END);
            button.setGravity(Gravity.CENTER);
            button.setMinWidth(0);
            button.setMinimumWidth(0);
            button.setMinHeight(dp(48));
            button.setPadding(dp(8), 0, dp(8), 0);

            int foreground = input.getCurrentTextColor() & 0x00ffffff;
            GradientDrawable fill = new GradientDrawable();
            fill.setCornerRadius(dp(24));
            fill.setColor(0x12000000 | foreground);
            button.setBackgroundTintList(null);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x26000000 | foreground), fill, null));
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnPreDrawListener(clearLegacyOffset);
        }

        @Override protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(clearLegacyOffset);
            super.onDetachedFromWindow();
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            avatars.measure(MeasureSpec.makeMeasureSpec(width / 3, MeasureSpec.AT_MOST), exact(avatarHeight));
            boolean hasAvatars = avatars.getMeasuredWidth() > 0;
            icon.setVisibility(hasAvatars ? GONE : VISIBLE);
            icon.measure(exact(Math.min(iconWidth, width)), exact(iconHeight));
            int leadingWidth = hasAvatars ? avatars.getMeasuredWidth() : icon.getMeasuredWidth();

            boolean showSearch = button.getVisibility() != GONE;
            int buttonWidth = 0;
            int rowHeight = Math.max(dp(48), avatarHeight);
            if (showSearch) {
                int maxButtonWidth = Math.min(dp(128), width * 2 / 5);
                button.measure(MeasureSpec.makeMeasureSpec(maxButtonWidth, MeasureSpec.AT_MOST), heightSpec);
                buttonWidth = button.getMeasuredWidth();
                rowHeight = Math.max(rowHeight, button.getMeasuredHeight());
            }
            int height = resolveSize(rowHeight, heightSpec);
            input.measure(exact(Math.max(0, width - leadingWidth - buttonWidth)), exact(height));
            setMeasuredDimension(width, height);
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            place(avatars, 0);
            if (icon.getVisibility() != GONE) place(icon, 0);
            int leadingWidth = icon.getVisibility() == GONE ? avatars.getMeasuredWidth() : icon.getMeasuredWidth();
            place(input, leadingWidth);
            if (button.getVisibility() != GONE) place(button, getWidth() - button.getMeasuredWidth());
        }

        private void place(View child, int start) {
            int width = child.getMeasuredWidth();
            int height = child.getMeasuredHeight();
            int left = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? getWidth() - start - width : start;
            int top = (getHeight() - height) / 2;
            child.layout(left, top, left + width, top + height);
        }

        private int dp(int value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }

        private static int exact(int size) {
            return MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY);
        }
    }
}
