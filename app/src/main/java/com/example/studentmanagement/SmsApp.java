package com.example.studentmanagement;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.studentmanagement.data.SmsRepository;

/** Applies the saved light/dark theme before any screen is created. */
public class SmsApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        int mode = getSharedPreferences(SmsRepository.PREFS_NAME, MODE_PRIVATE)
                .getInt(SmsRepository.KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
