package com.example.videoviewer.presentation.channel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.videoviewer.domain.model.Channel;
import com.example.videoviewer.domain.usecase.GetChannelsUseCase;

import java.util.List;

public class ChannelViewModel extends ViewModel {

    private final GetChannelsUseCase getChannelsUseCase;
    private final MutableLiveData<List<Channel>> channels = new MutableLiveData<>();

    public ChannelViewModel(@NonNull GetChannelsUseCase getChannelsUseCase) {
        this.getChannelsUseCase = getChannelsUseCase;
        load();
    }

    private void load() {
        channels.setValue(getChannelsUseCase.execute());
    }

    @NonNull
    public LiveData<List<Channel>> getChannels() {
        return channels;
    }
}
