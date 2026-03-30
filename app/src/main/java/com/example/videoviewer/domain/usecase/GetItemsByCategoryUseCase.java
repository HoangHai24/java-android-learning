package com.example.videoviewer.domain.usecase;

import androidx.annotation.NonNull;

import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.domain.repository.ContentRepository;

import java.util.List;

public final class GetItemsByCategoryUseCase {

    private final ContentRepository repository;

    public GetItemsByCategoryUseCase(@NonNull ContentRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public List<ContentItem> execute(@NonNull String categoryId) {
        return repository.getItemsByCategoryId(categoryId);
    }
}
