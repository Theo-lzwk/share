package com.hengye.share.ui.adaptive;

import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/** Settings-sheet chrome for LEc's existing Material bottom sheet. */
public final class ShareSheet extends LinearLayout implements BarColors.Target {
    // Material's design_bottom_sheet is named lf in the decoded resources.
    private static final int DESIGN_BOTTOM_SHEET = 0x7f0a01c1;
    private final GradientDrawable handleBackground = new GradientDrawable();
    private final FrameLayout handle;
    private final View.OnLayoutChangeListener resized = (v, l, t, r, b, ol, ot, or, ob) -> resize(r - l);
    private View sheet, coordinator;

    public static View wrap(View grid, Dialog dialog) {
        if (dialog == null) return grid;
        Window window = dialog.getWindow();
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(Color.alpha(SettingsSheet.DIM_COLOR) / 255f);
        }
        return new ShareSheet(grid);
    }

    private ShareSheet(View grid) {
        super(grid.getContext());
        setOrientation(VERTICAL);
        setLayoutParams(new ViewGroup.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        if (grid.getBackground() instanceof ColorDrawable)
            setBackgroundColor(((ColorDrawable) grid.getBackground()).getColor());
        handle = SettingsSheet.createHandleZone(getContext(), handleBackground);
        addView(handle, new LayoutParams(LayoutParams.MATCH_PARENT, dp(SettingsSheet.HANDLE_ZONE_DP)));
        addView(grid, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        refreshBarPalette();
    }

    public static int widthPx(int windowWidthPx, boolean inner, float density) {
        return inner ? SettingsSheet.sheetWidthPx(windowWidthPx, density, FeedColumns.MAX_COLUMN_DP)
                : Math.max(0, windowWidthPx);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!(getParent() instanceof View)) return;
        sheet = (View) getParent();
        if (sheet.getId() != DESIGN_BOTTOM_SHEET || !(sheet.getParent() instanceof View)) return;
        coordinator = (View) sheet.getParent();
        sheet.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                SettingsSheet.roundedSheetOutline(view, outline);
            }
        });
        sheet.setClipToOutline(true);
        coordinator.addOnLayoutChangeListener(resized);
        BarColors.watch(this);
        refreshBarPalette();
        resize(coordinator.getWidth());
    }

    @Override protected void onDetachedFromWindow() {
        if (coordinator != null) coordinator.removeOnLayoutChangeListener(resized);
        BarColors.forget(this);
        coordinator = null;
        sheet = null;
        super.onDetachedFromWindow();
    }

    @Override protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        ViewGroup.LayoutParams zone = handle.getLayoutParams();
        zone.height = dp(SettingsSheet.HANDLE_ZONE_DP);
        handle.setLayoutParams(zone);
        View mark = handle.getChildAt(0);
        ViewGroup.LayoutParams markSize = mark.getLayoutParams();
        markSize.width = dp(SettingsSheet.HANDLE_WIDTH_DP);
        markSize.height = dp(SettingsSheet.HANDLE_HEIGHT_DP);
        mark.setLayoutParams(markSize);
        handleBackground.setCornerRadius(markSize.height / 2f);
        if (sheet != null) sheet.invalidateOutline();
        resize(0);
    }

    private void resize(int containerWidth) {
        if (coordinator == null || !(sheet.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        int[] window = AdaptiveWindow.window(this);
        int available = (containerWidth > 0 ? containerWidth : dp(window[0]))
                - coordinator.getPaddingLeft() - coordinator.getPaddingRight();
        if (available <= 0) return;
        float density = getResources().getDisplayMetrics().density;
        int width = widthPx(available, AdaptiveWindow.useRail(window[2]), density);
        int start = (available - width) / 2;
        int end = available - width - start;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) sheet.getLayoutParams();
        if (params.width == LayoutParams.MATCH_PARENT && params.leftMargin == start && params.rightMargin == end) return;
        params.width = LayoutParams.MATCH_PARENT;
        params.leftMargin = start;
        params.rightMargin = end;
        sheet.setLayoutParams(params);
    }

    @Override public void refreshBarPalette() {
        handleBackground.setColor(BarColors.secondary());
    }

    private int dp(int value) { return AdaptiveWindow.dp(this, value); }
}
