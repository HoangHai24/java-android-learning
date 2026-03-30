package com.example.videoviewer.presentation.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.videoviewer.di.AppContainer;
import com.example.videoviewer.presentation.channel.ChannelViewModel;
import com.example.videoviewer.presentation.home.HomeViewModel;

public final class ViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer container;

    public ViewModelFactory(@NonNull AppContainer container) {
        this.container = container;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass == HomeViewModel.class) {
            return (T) new HomeViewModel(container.getGetHomeSectionsUseCase());
        }
        if (modelClass == ChannelViewModel.class) {
            return (T) new ChannelViewModel(container.getGetChannelsUseCase());
        }
        throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
    }
}
