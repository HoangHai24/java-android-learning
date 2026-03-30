package com.example.videoviewer.domain.model;

import androidx.annotation.NonNull;

/** Danh mục nội dung trên Home. */
public final class Category {

    private final String id;
    private final String title;

    public Category(@NonNull String id, @NonNull String title) {
        this.id = id;
        this.title = title;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }
}
