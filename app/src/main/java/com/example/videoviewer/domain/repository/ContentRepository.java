package com.example.videoviewer.domain.repository;

import androidx.annotation.NonNull;

import com.example.videoviewer.domain.model.Channel;
import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.domain.model.HomeSection;

import java.util.List;

/** Cổng truy cập dữ liệu nội dung — domain không biết nguồn (API/DB/giả lập). */
public interface ContentRepository {

    @NonNull
    List<HomeSection> getHomeSections();

    @NonNull
    List<Channel> getChannels();

    @NonNull
    List<ContentItem> getItemsByCategoryId(@NonNull String categoryId);
}
