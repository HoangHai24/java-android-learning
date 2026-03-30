package com.example.videoviewer.domain.usecase;

import androidx.annotation.NonNull;

import com.example.videoviewer.domain.model.Channel;
import com.example.videoviewer.domain.repository.ContentRepository;

import java.util.List;

public final class GetChannelsUseCase {

    private final ContentRepository repository;

    public GetChannelsUseCase(@NonNull ContentRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public List<Channel> execute() {
        return repository.getChannels();
    }
}
