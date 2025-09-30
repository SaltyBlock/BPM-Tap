package com.example.a20250930t1;

import android.app.Application;

import com.google.android.material.color.DynamicColors;

public class T1App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this);
    }
}
