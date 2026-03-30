package com.example.videoviewer.domain.usecase;

import androidx.annotation.NonNull;

import com.example.videoviewer.domain.model.HomeSection;
import com.example.videoviewer.domain.repository.ContentRepository;

import java.util.List;

public final class GetHomeSectionsUseCase {

    private final ContentRepository repository;

    public GetHomeSectionsUseCase(@NonNull ContentRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public List<HomeSection> execute() {
        return repository.getHomeSections();
    }
}
