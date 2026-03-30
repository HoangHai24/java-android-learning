package com.example.videoviewer.data.repository;

import androidx.annotation.NonNull;

import com.example.videoviewer.data.datasource.FakeContentLocalDataSource;
import com.example.videoviewer.domain.model.Channel;
import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.domain.model.HomeSection;
import com.example.videoviewer.domain.repository.ContentRepository;

import java.util.List;

public final class ContentRepositoryImpl implements ContentRepository {

    private final FakeContentLocalDataSource localDataSource;

    public ContentRepositoryImpl(@NonNull FakeContentLocalDataSource localDataSource) {
        this.localDataSource = localDataSource;
    }

    @NonNull
    @Override
    public List<HomeSection> getHomeSections() {
        return localDataSource.getHomeSections();
    }

    @NonNull
    @Override
    public List<Channel> getChannels() {
        return localDataSource.getChannels();
    }

    @NonNull
    @Override
    public List<ContentItem> getItemsByCategoryId(@NonNull String categoryId) {
        return localDataSource.getItemsByCategoryId(categoryId);
    }
}
