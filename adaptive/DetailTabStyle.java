package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import java.util.WeakHashMap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Presentation for the detail pager tabs and the single-page sticky copy. */
public final class DetailTabStyle {
    private final int repost, comment, like;
    private final int rowInset;
    private final WeakHashMap<TextView, CountLabel> counts = new WeakHashMap<>();

    public DetailTabStyle(Context context) {
        Resources res = context.getResources();
        String pkg = context.getPackageName();
        repost = res.getIdentifier("se", "drawable", pkg);
        comment = res.getIdentifier("qj", "drawable", pkg);
        like = res.getIdentifier("rf", "drawable", pkg);
        rowInset = res.getIdentifier("eo", "dimen", pkg);
    }

    /** Index count denotes the right edge; only the final cell absorbs rounding. */
    public static int cellEdge(int viewport,int count,int inset,int index) {
        int margin = Math.min(inset, viewport/2);
        int space = viewport-2*margin;
        return margin + (index==count ? space : index*(space/count));
    }

    public void prepare(HorizontalScrollView tabs,int widthSpec) {
        int width = View.MeasureSpec.getSize(widthSpec);
        LinearLayout strip = (LinearLayout)tabs.getChildAt(0);
        int count = strip.getChildCount();
        if (count==0 || width==0) return;
        int inset = Math.min(width/2,tabs.getResources().getDimensionPixelSize(rowInset));
        if (strip.getPaddingLeft()!=inset || strip.getPaddingRight()!=inset)
            strip.setPadding(inset,strip.getPaddingTop(),inset,strip.getPaddingBottom());
        for (int i = 0; i < count; i++) {
            LinearLayout tab = (LinearLayout)strip.getChildAt(i);
            int cell = cellEdge(width,count,inset,i+1)-cellEdge(width,count,inset,i);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams)tab.getLayoutParams();
            if (lp.width!=cell || lp.weight!=0) {
                lp.width = cell;
                lp.weight = 0;
                tab.setLayoutParams(lp);
            }
            int gravity = Gravity.START | Gravity.CENTER_VERTICAL;
            if (tab.getGravity()!=gravity) tab.setGravity(gravity);
            TextView label = findLabel(tab);
            if (label == null) continue;
            if (label.getGravity()!=gravity) label.setGravity(gravity);
            if (label.getParent()==tab) {
                LinearLayout.LayoutParams child = (LinearLayout.LayoutParams)label.getLayoutParams();
                if (child.gravity!=gravity) {
                    child.gravity=gravity;
                    label.setLayoutParams(child);
                }
            }
            int icon = i == 0 ? repost : i == 1 ? comment : i == count - 1 ? like : 0;
            setIcon(label, icon);
            CountLabel fit = counts.get(label);
            if (fit==null) {
                fit = new CountLabel();
                counts.put(label,fit);
            }
            fit.apply(label,cell-label.getCompoundPaddingLeft()-label.getCompoundPaddingRight());
        }
    }

    public static int countMode(float available,float fullWidth,float smallWidth) {
        return fullWidth<=available ? 0 : smallWidth<=available ? 1 : 2;
    }

    private static final class CountLabel {
        CharSequence original, displayed;
        int mode, size;
        void apply(TextView label,int available) {
            CharSequence current = label.getText();
            if (current!=displayed || original==null) {
                original=current;
                displayed=current;
                mode=0;
            }
            String full=original.toString();
            int start=full.lastIndexOf('(');
            if (start<0 || !full.endsWith(")")) return;
            while (start>0 && Character.isWhitespace(full.charAt(start-1))) start--;
            float normal=label.getTextSize();
            float delta=TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,2,label.getResources().getDisplayMetrics());
            int small=Math.max(1,Math.round(normal-delta));
            float nameWidth=label.getPaint().measureText(full,0,start);
            float countWidth=label.getPaint().measureText(full,start,full.length());
            int next=countMode(available,nameWidth+countWidth,nameWidth+countWidth*small/normal);
            if (mode==next && (next!=1 || size==small)) return;
            CharSequence result=original;
            if (next==1) {
                SpannableString styled=new SpannableString(original);
                styled.setSpan(new AbsoluteSizeSpan(small),start,full.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                result=styled;
            } else if (next==2) result=original.subSequence(0,start);
            label.setText(result);
            displayed=label.getText();
            mode=next;
            size=small;
        }
    }

    /** Material normally centers the content-width rectangle within its tab. */
    public static RectF indicator(View cell) {
        TextView label=findLabel(cell);
        if (label==null || label.getLayout()==null || label.getLayout().getLineCount()==0)
            return new RectF(cell.getLeft(),cell.getTop(),cell.getLeft(),cell.getBottom());
        float x=cell.getLeft();
        for (View child=label;child!=cell;child=(View)child.getParent()) x+=child.getLeft();
        Layout layout=label.getLayout();
        x+=label.getCompoundPaddingLeft()+layout.getLineLeft(0);
        return new RectF(x,cell.getTop(),x+layout.getLineWidth(0),cell.getBottom());
    }

    private static TextView findLabel(View view) {
        if (view instanceof TextView) return (TextView)view;
        if (view instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup)view;
            for (int i = 0; i < parent.getChildCount(); i++) {
                TextView found = findLabel(parent.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void setIcon(TextView label, int id) {
        Drawable current = label.getCompoundDrawablesRelative()[0];
        if (id == 0) {
            if (current instanceof LabelIcon) label.setCompoundDrawablesRelative(null, null, null, null);
            return;
        }
        int size = AdaptiveWindow.dp(label, 18);
        if (current instanceof LabelIcon && ((LabelIcon)current).id == id && current.getBounds().width() == size) return;
        Drawable icon = new LabelIcon(label, id);
        icon.setBounds(0, 0, size, size);
        label.setCompoundDrawablePadding(AdaptiveWindow.dp(label, 6));
        label.setCompoundDrawablesRelative(icon, null, null, null);
    }

    private static final class LabelIcon extends InsetDrawable {
        final TextView label;
        final int id;
        int ink;

        LabelIcon(TextView label, int id) {
            super(label.getContext().getDrawable(id).mutate(), 0);
            this.label = label;
            this.id = id;
            ink = label.getCurrentTextColor();
            setTint(ink);
        }

        @Override public void draw(Canvas canvas) {
            int color = label.getCurrentTextColor();
            if (ink != color) {
                ink = color;
                setTint(ink);
            }
            super.draw(canvas);
        }
    }
}
