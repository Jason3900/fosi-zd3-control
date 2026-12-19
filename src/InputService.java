package io.jason.zd3remote;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

public final class InputService extends RemoteViewsService {
    @Override public RemoteViewsFactory onGetViewFactory(Intent intent) {
        Context context = Languages.localized(this);
        return new RemoteViewsFactory() {
            @Override public int getCount() { return InputWheel.INPUTS.length; }
            @Override public long getItemId(int index) { return index; }
            @Override public boolean hasStableIds() { return true; }
            @Override public int getViewTypeCount() { return 1; }
            @Override public RemoteViews getLoadingView() { return null; }
            @Override public void onCreate() {}
            @Override public void onDestroy() {}
            @Override public void onDataSetChanged() {}

            @Override public RemoteViews getViewAt(int index) {
                Key key = InputWheel.INPUTS[index];
                RemoteViews row = new RemoteViews(getPackageName(), R.layout.widget_input);
                row.setImageViewResource(R.id.input, InputWheel.ICONS[index]);
                row.setContentDescription(R.id.input, context.getString(key.label));
                row.setOnClickFillInIntent(R.id.input, new Intent().putExtra("key", key.name()));
                return row;
            }
        };
    }
}
