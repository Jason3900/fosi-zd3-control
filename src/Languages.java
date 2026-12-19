package io.jason.zd3remote;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.LocaleManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;
import java.util.Arrays;
import java.util.Locale;

final class Languages {
    private static final String[] TAGS = {"", "en", "zh-Hans", "zh-Hant", "de", "es", "fr",
            "id", "it", "ja", "ko", "pt", "ru"};

    private static String selected(Context context) {
        if (Build.VERSION.SDK_INT >= 33) {
            LocaleList locales = context.getSystemService(LocaleManager.class).getApplicationLocales();
            return locales.isEmpty() ? "" : locales.get(0).toLanguageTag();
        }
        return context.getSharedPreferences("settings", 0).getString("language", "");
    }

    // Android 13+ applies the saved application locale to the activity automatically.
    static Context localized(Context context) {
        String tag = selected(context);
        if (tag.isEmpty()) return context;
        Configuration config = new Configuration();
        config.setLocale(Locale.forLanguageTag(tag));
        return context.createConfigurationContext(config);
    }

    static void show(Activity activity) {
        String[] names = {activity.getString(R.string.system_language), "English", "简体中文",
                "繁體中文", "Deutsch", "Español", "Français", "Bahasa Indonesia", "Italiano",
                "日本語", "한국어", "Português", "Русский"};
        int current = Arrays.asList(TAGS).indexOf(selected(activity));
        new AlertDialog.Builder(activity)
                .setTitle(R.string.language)
                .setSingleChoiceItems(names, current, (dialog, index) -> {
                    dialog.dismiss();
                    if (index == current) return;
                    String tag = TAGS[index];
                    if (Build.VERSION.SDK_INT >= 33) {
                        activity.getSystemService(LocaleManager.class)
                                .setApplicationLocales(LocaleList.forLanguageTags(tag));
                    } else {
                        activity.getSharedPreferences("settings", 0).edit().putString("language", tag).apply();
                        RemoteWidget.refresh(activity.getApplicationContext());
                        activity.recreate();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
