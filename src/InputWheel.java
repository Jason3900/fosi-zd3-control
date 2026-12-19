package io.jason.zd3remote;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.function.Consumer;

final class InputWheel extends FrameLayout {
    static final Key[] INPUTS = {Key.USB, Key.HDMI, Key.OPTICAL, Key.COAX, Key.BT};
    static final int[] ICONS = {R.drawable.ic_usb, R.drawable.ic_hdmi, R.drawable.ic_optical,
            R.drawable.ic_coax, R.drawable.ic_bt};
    private final Consumer<Key> send;
    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int slop;
    private float position;
    private int selected;
    private ValueAnimator animator;
    private float startX;
    private float startY;
    private float startPosition;

    InputWheel(Context context, int initialIndex, Consumer<Key> send) {
        super(context);
        this.send = send;
        selected = Math.floorMod(initialIndex, INPUTS.length);
        position = selected;
        density = getResources().getDisplayMetrics().density;
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        setWillNotDraw(false);
        for (int i = 0; i < INPUTS.length; i++) {
            Key key = INPUTS[i];
            TextView tile = new TextView(context);
            tile.setGravity(Gravity.CENTER);
            tile.setText(key == Key.HDMI ? "HDMI" : context.getString(key.label));
            tile.setTextSize(12);
            tile.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            tile.setContentDescription(context.getString(key.label));
            tile.setIncludeFontPadding(false);
            tile.setSingleLine();
            tile.setAutoSizeTextTypeUniformWithConfiguration(8, 12, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
            Drawable icon = context.getDrawable(ICONS[i]).mutate();
            int size = Math.round(26 * density);
            icon.setBounds(0, 0, size, size);
            tile.setCompoundDrawables(null, icon, null, null);
            tile.setCompoundDrawablePadding(Math.round(6 * density));
            int index = i;
            tile.setOnClickListener(v -> snap(Math.round(position + distance(index)), true));
            addView(tile, new LayoutParams(0, -2, Gravity.CENTER));
        }
    }

    private float distance(int index) {
        float delta = index - position;
        return delta - INPUTS.length * Math.round(delta / INPUTS.length);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec) / INPUTS.length;
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).getLayoutParams().width = width;
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        render();
    }

    private void render() {
        float step = getWidth() / (float) INPUTS.length;
        for (int i = 0; i < INPUTS.length; i++) {
            float delta = distance(i);
            float offset = Math.abs(delta);
            TextView tile = (TextView) getChildAt(i);
            tile.setTranslationX(delta * step);
            float scale = 1f - 0.09f * offset;
            tile.setScaleX(scale);
            tile.setScaleY(scale);
            tile.setAlpha(Math.min(1f, (INPUTS.length / 2f - offset) * 2f));
            int color = offset < 0.5f ? 0xffff8a50 : offset < 1.5f ? 0xffdadce1 : 0xff9fa3aa;
            if (tile.getCurrentTextColor() != color) {
                tile.setTextColor(color);
                tile.getCompoundDrawables()[1].setTint(color);
            }
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float step = getWidth() / (float)INPUTS.length;
        float r = 16 * density;
        paint.setColor(0xff313236);
        canvas.drawRoundRect(2 * step, 5 * density, 3 * step, getHeight() - 5 * density, r, r, paint);
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        // Handle the entire row consistently, including the gaps around scaled icons.
        return true;
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            stopAnimation();
            startX = event.getX();
            startY = event.getY();
            startPosition = position;
            return true;
        }
        if (Float.isNaN(startX)) return true;
        float dx = startX - event.getX();
        float dy = Math.abs(event.getY() - startY);
        if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN
                || (dy > slop && dy > Math.abs(dx))) {
            resetGesture();
            return true;
        }
        float step = getWidth() / (float) INPUTS.length;
        if (Math.abs(dx) > slop) {
            getParent().requestDisallowInterceptTouchEvent(true);
            position = startPosition + dx / step;
            render();
        }
        if (action == MotionEvent.ACTION_UP) {
            if (position != startPosition) {
                int target = Math.round(startPosition + dx / step);
                snap(target, Math.floorMod(target, INPUTS.length) != selected);
            } else {
                float relative = (startX - getWidth() / 2f) / step;
                int index = Math.floorMod(Math.round(position + relative), INPUTS.length);
                getChildAt(index).performClick();
            }
        }
        return true;
    }

    private void snap(int target, boolean transmit) {
        stopAnimation();
        animator = ValueAnimator.ofFloat(position, target);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.setDuration(Math.abs(target - position) < 0.01f ? 0 : 180);
        animator.addUpdateListener(animation -> {
            position = (float) animation.getAnimatedValue();
            render();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                selected = Math.floorMod(target, INPUTS.length);
                position = selected;
                render();
                animator = null;
                if (transmit) send.accept(INPUTS[selected]);
            }
        });
        animator.start();
    }

    private void stopAnimation() {
        if (animator != null) {
            animator.removeAllListeners();
            animator.cancel();
            animator = null;
        }
    }

    void resetGesture() {
        startX = Float.NaN;
        stopAnimation();
        position = selected;
        render();
    }

    int selectedIndex() {
        return selected;
    }
}
