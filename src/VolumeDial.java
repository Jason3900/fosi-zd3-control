package io.jason.zd3remote;

import android.content.Context;
import android.graphics.*;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import java.util.function.Consumer;

final class VolumeDial extends FrameLayout {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SlideSteps steps = new SlideSteps();
    private final String muteLabel;
    private final int size;
    private final float density;
    private Consumer<Key> listener;
    private boolean cancelled;
    private int direction;

    VolumeDial(Context context, int size, ImageButton down, ImageButton mute, ImageButton up) {
        super(context);
        this.size = size;
        muteLabel = context.getString(R.string.mute);
        density = getResources().getDisplayMetrics().density;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setWillNotDraw(false);
        addSide(down, Gravity.LEFT);
        addSide(up, Gravity.RIGHT);
        int center = Math.round(size * 0.31f);
        int pad = Math.max(0, (center - Math.round(27 * density)) / 2);
        mute.setPadding(pad, pad, pad, pad);
        addView(mute, new LayoutParams(center, center, Gravity.CENTER));
    }

    void setSlideListener(Consumer<Key> listener) {
        this.listener = listener;
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            cancelled = false;
            steps.begin(event.getY());
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        if (cancelled) return true;
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            cancelled = true;
            if (direction == 0) cancelPress(event);
            endGesture();
            return true;
        }
        // A short flick may deliver its first step at lift-off. Never repeat on release.
        if (action == MotionEvent.ACTION_MOVE || (action == MotionEvent.ACTION_UP && direction == 0)) {
            Key key = steps.move(event.getY(), 15 * density, event.getEventTime());
            if (key != null) {
                if (direction == 0) cancelPress(event);
                setDirection(key == Key.UP ? 1 : -1);
                listener.accept(key);
            }
        }
        if (direction == 0) super.dispatchTouchEvent(event);
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) endGesture();
        return true;
    }

    private void cancelPress(MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        super.dispatchTouchEvent(cancel);
        cancel.recycle();
    }

    private void endGesture() {
        steps.end();
        setDirection(0);
        getParent().requestDisallowInterceptTouchEvent(false);
    }

    private void setDirection(int value) {
        if (direction == value) return;
        direction = value;
        invalidate();
    }

    private void addSide(ImageButton button, int side) {
        int width = Math.round(size * 0.25f);
        int height = Math.round(size * 0.47f);
        int icon = Math.round(38 * density);
        int insetX = (width - icon) / 2;
        int insetY = (height - icon) / 2;
        button.setPadding(insetX, insetY, insetX, insetY);
        LayoutParams params = new LayoutParams(width, height, side | Gravity.CENTER_VERTICAL);
        params.leftMargin = params.rightMargin = Math.round(size * 0.09f);
        addView(button, params);
    }

    private static final class Ring {
        final float radius;
        final Shader gradient;

        Ring(float radius, int top, int bottom) {
            this.radius = radius;
            gradient = new LinearGradient(0, -radius, 0, radius, top, bottom, Shader.TileMode.CLAMP);
        }
    }

    private final Ring[] rings = {
        new Ring(117, 0xff060708, 0xff1c1d1f),
        new Ring(112, 0xff737579, 0xff303238),
        new Ring(110.5f, 0xff393b40, 0xff1d1e21),
        new Ring(104, 0xff222327, 0xff48494c),
        new Ring(103, 0xff33353a, 0xff232427),
        new Ring(47, 0xff0f1012, 0xff46474a),
        new Ring(44, 0xff55575c, 0xff18191c),
        new Ring(43, 0xff36383e, 0xff292a2e)
    };

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        float radius = size / 2f;
        canvas.translate(radius, radius);
        canvas.scale(radius / 140f, radius / 140f);
        for (int tick = -36; tick <= 36; tick++) {
            canvas.save();
            canvas.rotate(tick * 4f);
            boolean major = tick % 6 == 0;
            boolean active = tick * direction > 0;
            paint.setColor(major || active ? 0xffff8247 : 0xff62666c);
            paint.setStrokeWidth(major ? 2.6f : 1.4f);
            canvas.drawLine(0, -134, 0, major ? -123 : -129, paint);
            canvas.restore();
        }
        for (Ring ring : rings) {
            paint.setShader(ring.gradient);
            canvas.drawCircle(0, 0, ring.radius, paint);
        }
        paint.setShader(null);
        paint.setColor(0xffbbbdc2);
        paint.setTextSize(11);
        paint.setLetterSpacing(0.2f);
        canvas.drawText("VOL", 0, -70, paint);
        paint.setLetterSpacing(0);
        paint.setTextSize(12);
        canvas.drawText(muteLabel, 0, 79, paint);
        canvas.restore();
    }
}
