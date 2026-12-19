package io.jason.zd3remote;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.Toast;

public final class RemoteWidget extends AppWidgetProvider {
    private static final String SEND = "io.jason.zd3remote.SEND";
    private static final int FLAGS = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, RemoteWidget.class));
        if (ids.length > 0) new RemoteWidget().onUpdate(context, manager, ids);
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        Context localized = Languages.localized(context);
        for (int id : ids) {
            update(localized, manager, id, manager.getAppWidgetOptions(id));
        }
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager,
                                                     int id, Bundle options) {
        update(Languages.localized(context), manager, id, options);
    }

    private static void update(Context context, AppWidgetManager manager, int id, Bundle options) {
        boolean compact = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) < 220;
        RemoteViews views = new RemoteViews(context.getPackageName(),
                compact ? R.layout.widget_compact : R.layout.widget);
        views.setContentDescription(R.id.open, context.getString(R.string.open));
        Intent open = new Intent(context, MainActivity.class);
        views.setOnClickPendingIntent(R.id.open, PendingIntent.getActivity(context, 0, open, FLAGS));
        bind(context, views, R.id.down, Key.DOWN);
        bind(context, views, R.id.mute, Key.MUTE);
        bind(context, views, R.id.up, Key.UP);
        bind(context, views, R.id.power, Key.POWER);
        if (compact) {
            views.setViewVisibility(R.id.input_preview, View.GONE);
            views.setViewVisibility(R.id.inputs, View.VISIBLE);
            // Give each widget and locale its own adapter so the launcher refreshes the labels.
            String locale = context.getResources().getConfiguration().getLocales().get(0).toLanguageTag();
            Intent adapter = new Intent(context, InputService.class)
                    .setData(Uri.parse("zd3:inputs/" + id + "/" + locale));
            views.setRemoteAdapter(R.id.inputs, adapter);
            Intent send = new Intent(context, RemoteWidget.class).setAction(SEND);
            int flags = Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0;
            views.setPendingIntentTemplate(R.id.inputs, PendingIntent.getBroadcast(context, 0, send, flags));
        } else {
            bind(context, views, R.id.usb, Key.USB);
            bind(context, views, R.id.hdmi, Key.HDMI);
            bind(context, views, R.id.optical, Key.OPTICAL);
            bind(context, views, R.id.coax, Key.COAX);
            bind(context, views, R.id.bt, Key.BT);
        }
        manager.updateAppWidget(id, views);
    }

    private static void bind(Context context, RemoteViews views, int id, Key key) {
        views.setContentDescription(id, context.getString(key.label));
        Intent intent = new Intent(context, RemoteWidget.class)
                .setAction(SEND).putExtra("key", key.name());
        views.setOnClickPendingIntent(id, PendingIntent.getBroadcast(context, id, intent, FLAGS));
    }

    @Override public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_LOCALE_CHANGED.equals(intent.getAction())
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) {
            refresh(context);
            return;
        }
        if (!SEND.equals(intent.getAction())) {
            super.onReceive(context, intent);
            return;
        }
        String name = intent.getStringExtra("key");
        if (name == null) return;
        Key key;
        try {
            key = Key.valueOf(name);
        } catch (IllegalArgumentException unknownKey) {
            return;
        }
        PendingResult result = goAsync();
        Infrared.send(context, key, error -> {
            try {
                if (error != 0) {
                    String message = Languages.localized(context).getString(error);
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                }
            } finally {
                result.finish();
            }
        });
    }
}
