package io.jason.zd3remote;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.Toast;

public final class RemoteWidget extends AppWidgetProvider {
    private static final String SEND = "io.jason.zd3remote.SEND";
    private static final int FLAGS = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget);
        Intent open = new Intent(context, MainActivity.class);
        views.setOnClickPendingIntent(R.id.open, PendingIntent.getActivity(context, 0, open, FLAGS));
        bind(context, views, R.id.down, Key.DOWN);
        bind(context, views, R.id.mute, Key.MUTE);
        bind(context, views, R.id.up, Key.UP);
        bind(context, views, R.id.power, Key.POWER);
        bind(context, views, R.id.usb, Key.USB);
        bind(context, views, R.id.hdmi, Key.HDMI);
        bind(context, views, R.id.optical, Key.OPTICAL);
        bind(context, views, R.id.coax, Key.COAX);
        bind(context, views, R.id.bt, Key.BT);
        manager.updateAppWidget(ids, views);
    }

    private static void bind(Context context, RemoteViews views, int id, Key key) {
        Intent intent = new Intent(context, RemoteWidget.class)
                .setAction(SEND).putExtra("key", key.name());
        views.setOnClickPendingIntent(id, PendingIntent.getBroadcast(context, id, intent, FLAGS));
    }

    @Override public void onReceive(Context context, Intent intent) {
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
                if (error != null) Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
            } finally {
                result.finish();
            }
        });
    }
}
