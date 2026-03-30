package com.example.videoviewer.di;

import androidx.annotation.NonNull;

import com.example.videoviewer.data.datasource.FakeContentLocalDataSource;
import com.example.videoviewer.data.repository.ContentRepositoryImpl;
import com.example.videoviewer.domain.repository.ContentRepository;
import com.example.videoviewer.domain.usecase.GetChannelsUseCase;
import com.example.videoviewer.domain.usecase.GetHomeSectionsUseCase;
import com.example.videoviewer.domain.usecase.GetItemsByCategoryUseCase;

/**
 * Composition root đơn giản — thay bằng Hilt/Koin khi dự án lớn hơn.
 */
public final class AppContainer {

    private final GetHomeSectionsUseCase getHomeSectionsUseCase;
    private final GetChannelsUseCase getChannelsUseCase;
    private final GetItemsByCategoryUseCase getItemsByCategoryUseCase;

    public AppContainer() {
        ContentRepository repository = new ContentRepositoryImpl(new FakeContentLocalDataSource());
        this.getHomeSectionsUseCase = new GetHomeSectionsUseCase(repository);
        this.getChannelsUseCase = new GetChannelsUseCase(repository);
        this.getItemsByCategoryUseCase = new GetItemsByCategoryUseCase(repository);
    }

    @NonNull
    public GetHomeSectionsUseCase getGetHomeSectionsUseCase() {
        return getHomeSectionsUseCase;
    }

    @NonNull
    public GetChannelsUseCase getGetChannelsUseCase() {
        return getChannelsUseCase;
    }

    @NonNull
    public GetItemsByCategoryUseCase getGetItemsByCategoryUseCase() {
        return getItemsByCategoryUseCase;
    }
}
