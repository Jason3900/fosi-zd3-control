package io.jason.zd3remote;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import static android.widget.LinearLayout.LayoutParams;

public final class MainActivity extends Activity {
    private static final int WHITE = 0xfff5f4f0;
    private static final int GREY = 0xffa3a6ad;
    private static final int TILE = 0xff25272b;
    private static final int ORANGE = 0xffff803e;
    private final Runnable restore = this::resetStatus;
    private TextView status;
    private String idleText;
    private int lastRequest;
    private TextView widget;
    private int countBeforePin = -1;
    private final Runnable checkPin = this::checkWidgetAdded;
    private InputWheel wheel;
    private View repeatButton;
    private float spacing;

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int gap(int value) {
        return dp(value * spacing);
    }

    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(Build.VERSION.SDK_INT >= 33 ? base : Languages.localized(base));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        int input = state == null ? 0 : state.getInt("input");
        if (state != null) countBeforePin = state.getInt("beforePin", -1);
        ScrollView scroll = new ScrollView(this);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(scroll);
        scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                if (r <= l || b <= t) return;
                v.removeOnLayoutChangeListener(this);
                int width = r - l - v.getPaddingLeft() - v.getPaddingRight();
                int height = b - t - v.getPaddingTop() - v.getPaddingBottom();
                buildRemote(scroll, width, height, input);
            }
        });
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (wheel != null) state.putInt("input", wheel.selectedIndex());
        state.putInt("beforePin", countBeforePin);
    }

    private void buildRemote(ScrollView scroll, int width, int height, int input) {
        int content = Math.min(width - dp(40), dp(410));
        int dial = Math.min(content, Math.max(dp(200), Math.min(dp(302), height - dp(406))));
        spacing = Math.max(0.42f, Math.min(1.45f, (height - dial - dp(295)) / (float)dp(105)));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, gap(14), 0, gap(10));
        scroll.addView(body, new FrameLayout.LayoutParams(content, -2, Gravity.CENTER_HORIZONTAL));

        LinearLayout header = row();
        LinearLayout title = new LinearLayout(this);
        title.setOrientation(LinearLayout.VERTICAL);
        TextView brand = text("FOSI AUDIO", 11, ORANGE);
        brand.setLetterSpacing(0.18f);
        brand.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        title.addView(brand);
        TextView model = text("ZD3", 36, WHITE);
        model.setTypeface(Typeface.DEFAULT_BOLD);
        model.setLetterSpacing(-0.035f);
        model.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        title.addView(model);
        header.addView(title, new LayoutParams(0, -2, 1));
        ImageButton language = button(R.string.language, R.drawable.ic_language, TILE);
        language.setOnClickListener(v -> Languages.show(this));
        language.setTooltipText(getString(R.string.language));
        header.addView(language, square(50, 0));
        header.addView(icon(Key.DISPLAY, R.drawable.ic_display, TILE), square(50, 12));
        header.addView(icon(Key.POWER, R.drawable.ic_power, ORANGE), square(50, 12));
        body.addView(header, new LayoutParams(-1, -2));

        ImageButton down = icon(Key.DOWN, R.drawable.ic_down, 0);
        ImageButton up = icon(Key.UP, R.drawable.ic_up, 0);
        enableRepeat(down);
        enableRepeat(up);
        ImageButton mute = icon(Key.MUTE, R.drawable.ic_mute, 0);
        LayoutParams dialParams = new LayoutParams(dial, dial);
        dialParams.topMargin = gap(18);
        VolumeDial volume = new VolumeDial(this, dial, down, mute, up);
        volume.setSlideListener(key -> send(key, volume));
        body.addView(volume, dialParams);
        status = text("", 12, GREY);
        status.setMaxLines(1);
        status.setAutoSizeTextTypeUniformWithConfiguration(8, 12, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        idleText = getString(Infrared.emitter(this) == null ? R.string.no_ir : R.string.volume_hint);
        resetStatus();
        body.addView(status, new LayoutParams(-1, dp(23)));

        LinearLayout player = row();
        player.addView(icon(Key.PREVIOUS, R.drawable.ic_previous, TILE), square(48, 0));
        ImageButton play = icon(Key.PLAY, R.drawable.ic_play, 0xff36383c);
        LayoutParams playParams = square(52, 22);
        playParams.width = dp(86);
        player.addView(play, playParams);
        player.addView(icon(Key.NEXT, R.drawable.ic_next, TILE), square(48, 22));
        body.addView(player, block(52, 14));

        LinearLayout sources = row();
        sources.addView(text(getString(R.string.inputs), 13, GREY));
        sources.addView(new Space(this), new LayoutParams(0, 0, 1));
        sources.addView(text(getString(R.string.swipe), 12, GREY));
        body.addView(sources, block(22, 23));
        wheel = new InputWheel(this, input, key -> send(key, wheel));
        wheel.setBackground(surface(0xff1c1e21, 21));
        body.addView(wheel, block(84, 8));

        widget = text("", 13, GREY);
        widget.setMaxLines(1);
        widget.setAutoSizeTextTypeUniformWithConfiguration(8, 13, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        Drawable symbol = getDrawable(R.drawable.ic_widget).mutate();
        symbol.setTint(GREY);
        symbol.setBounds(0, 0, dp(17), dp(17));
        widget.setCompoundDrawables(symbol, null, null, null);
        widget.setCompoundDrawablePadding(dp(8));
        widget.setPadding(dp(16), 0, dp(16), 0);
        widget.setBackground(surface(Color.TRANSPARENT, 24));
        widget.setOnClickListener(v -> pinWidget());
        LayoutParams pinParams = block(48, 12);
        pinParams.width = -2;
        body.addView(widget, pinParams);
        updateWidgetLabel(widgetCount());
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private LayoutParams block(int height, int top) {
        LayoutParams params = new LayoutParams(-1, dp(height));
        params.topMargin = gap(top);
        return params;
    }

    private LayoutParams square(int size, int left) {
        LayoutParams params = new LayoutParams(dp(size), dp(size));
        params.leftMargin = dp(left);
        return params;
    }

    private Drawable surface(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(radius));
        return new RippleDrawable(ColorStateList.valueOf(0x44ffffff), background, mask);
    }

    private TextView text(String label, float size, int color) {
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(color);
        text.setTextSize(size);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setGravity(Gravity.CENTER);
        text.setIncludeFontPadding(false);
        return text;
    }

    private ImageButton icon(Key key, int drawable, int background) {
        ImageButton button = button(key.label, drawable, background);
        button.setOnClickListener(view -> send(key, view));
        return button;
    }

    private ImageButton button(int label, int drawable, int background) {
        ImageButton button = new ImageButton(this);
        button.setContentDescription(getString(label));
        button.setImageResource(drawable);
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setBackground(surface(background, 60));
        return button;
    }

    private void resetStatus() {
        status.setTextColor(GREY);
        status.setText(idleText);
    }

    private void send(Key key, View view) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        int request = ++lastRequest;
        Infrared.send(this, key, error -> {
            if (request != lastRequest || isDestroyed() || isFinishing()) return;
            status.removeCallbacks(restore);
            status.setTextColor(ORANGE);
            status.setText(error == 0 ? getString(R.string.sent, getString(key.label)) : getString(error));
            status.postDelayed(restore, 1100);
        });
    }

    private final Runnable repeat = new Runnable() {
        @Override public void run() {
            View button = repeatButton;
            if (button != null && button.isPressed() && hasWindowFocus()) {
                button.performClick();
                button.postDelayed(this, 180);
            }
        }
    };

    private void stopRepeat() {
        if (repeatButton != null) repeatButton.removeCallbacks(repeat);
        repeatButton = null;
    }

    private void enableRepeat(ImageButton button) {
        button.setOnLongClickListener(view -> {
            stopRepeat();
            repeatButton = view;
            view.performClick();
            view.postDelayed(repeat, 180);
            return true;
        });
        button.setOnTouchListener((view, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                    || action == MotionEvent.ACTION_DOWN) stopRepeat();
            return false;
        });
    }

    @Override protected void onPause() {
        stopRepeat();
        if (wheel != null) wheel.resetGesture();
        if (status != null) {
            lastRequest++;
            status.removeCallbacks(restore);
            resetStatus();
        }
        if (widget != null) widget.removeCallbacks(checkPin);
        super.onPause();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (widget == null) return;
        widget.removeCallbacks(checkPin);
        if (!focused) return;
        if (countBeforePin >= 0) widget.postDelayed(checkPin, 1000);
        else updateWidgetLabel(widgetCount());
    }

    private int widgetCount() {
        ComponentName provider = new ComponentName(this, RemoteWidget.class);
        return AppWidgetManager.getInstance(this).getAppWidgetIds(provider).length;
    }

    private void updateWidgetLabel(int count) {
        widget.setText(count > 0 ? R.string.another_widget : R.string.add_widget);
    }

    private void pinWidget() {
        if (countBeforePin >= 0) return;
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        ComponentName name = new ComponentName(this, RemoteWidget.class);
        countBeforePin = widgetCount();
        try {
            if (manager.isRequestPinAppWidgetSupported() && manager.requestPinAppWidget(name, null, null)) {
                // Some launchers accept the request, then close without showing a confirmation.
                widget.setText(R.string.wait_widget);
                widget.postDelayed(checkPin, 1200);
                return;
            }
        } catch (SecurityException | IllegalStateException ignored) {
            // The launcher can refuse to pin or the user profile may be locked.
        }
        countBeforePin = -1;
        showWidgetHelp();
    }

    private void checkWidgetAdded() {
        if (countBeforePin < 0 || !hasWindowFocus() || isFinishing() || isDestroyed()) return;
        int count = widgetCount();
        boolean added = count > countBeforePin;
        countBeforePin = -1;
        updateWidgetLabel(count);
        if (added) {
            Toast.makeText(this, R.string.added, Toast.LENGTH_LONG).show();
        } else if (count == 0) {
            showWidgetHelp();
        } else {
            Toast.makeText(this, R.string.not_added, Toast.LENGTH_SHORT).show();
        }
    }

    private void showWidgetHelp() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.not_added)
                .setNegativeButton(R.string.close, null);
        String manual = getString(R.string.manual, getString(R.string.app_name));
        if ("Xiaomi".equalsIgnoreCase(Build.MANUFACTURER)) {
            dialog.setMessage(getString(R.string.xiaomi) + "\n\n" + manual);
            dialog.setPositiveButton(R.string.settings, (d, which) -> openWidgetSettings());
        } else {
            dialog.setMessage(manual);
        }
        dialog.show();
    }

    private void openWidgetSettings() {
        Intent permissions = new Intent("miui.intent.action.APP_PERM_EDITOR")
                .setPackage("com.miui.securitycenter").putExtra("extra_pkgname", getPackageName());
        try {
            startActivity(permissions);
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
        }
    }
}
