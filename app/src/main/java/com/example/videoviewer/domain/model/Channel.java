package com.example.videoviewer.domain.model;

import androidx.annotation.NonNull;

/** Kênh truyền hình (luồng HLS demo). */
public final class Channel {

    private final String id;
    private final String name;
    private final String streamHlsUrl;

    public Channel(@NonNull String id, @NonNull String name, @NonNull String streamHlsUrl) {
        this.id = id;
        this.name = name;
        this.streamHlsUrl = streamHlsUrl;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @NonNull
    public String getStreamHlsUrl() {
        return streamHlsUrl;
    }
}
