package com.example.aichatbot.ui;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {
    private static final String PREF_NAME = "ai_chatbot_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USERNAME = "username";

    public static void saveUserId(Context context, long userId) {
        SharedPreferences prefs = getSharedPreferences(context);
        prefs.edit()
                .putLong(KEY_USER_ID, userId)
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .apply();
    }

    public static Long getUserId(Context context) {
        SharedPreferences prefs = getSharedPreferences(context);
        long userId = prefs.getLong(KEY_USER_ID, -1);
        return userId != -1L ? userId : null;
    }

    public static void saveUsername(Context context, String username) {
        SharedPreferences prefs = getSharedPreferences(context);
        prefs.edit().putString(KEY_USERNAME, username).apply();
    }

    public static String getUsername(Context context) {
        SharedPreferences prefs = getSharedPreferences(context);
        return prefs.getString(KEY_USERNAME, "");
    }

    public static boolean isLoggedIn(Context context) {
        return getSharedPreferences(context).getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public static void clearSession(Context context) {
        getSharedPreferences(context).edit().clear().apply();
    }

    private static SharedPreferences getSharedPreferences(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
