package com.example.videoviewer.domain.model;

import androidx.annotation.NonNull;

/** Một nội dung phát được (HLS). */
public final class ContentItem {

    private final String id;
    private final String title;
    private final String categoryId;
    private final String hlsUrl;

    public ContentItem(
            @NonNull String id,
            @NonNull String title,
            @NonNull String categoryId,
            @NonNull String hlsUrl
    ) {
        this.id = id;
        this.title = title;
        this.categoryId = categoryId;
        this.hlsUrl = hlsUrl;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @NonNull
    public String getCategoryId() {
        return categoryId;
    }

    @NonNull
    public String getHlsUrl() {
        return hlsUrl;
    }
}
