package com.example.videoviewer;

import android.app.Application;

import androidx.annotation.NonNull;

import com.example.videoviewer.di.AppContainer;

public class VideoViewerApplication extends Application {

    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer();
    }

    @NonNull
    public AppContainer getAppContainer() {
        return appContainer;
    }
}
