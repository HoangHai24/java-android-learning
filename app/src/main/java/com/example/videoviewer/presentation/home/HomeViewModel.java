package com.example.videoviewer.presentation.home;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.videoviewer.domain.model.HomeSection;
import com.example.videoviewer.domain.usecase.GetHomeSectionsUseCase;

import java.util.List;

public class HomeViewModel extends ViewModel {

    private final GetHomeSectionsUseCase getHomeSectionsUseCase;
    private final MutableLiveData<List<HomeSection>> sections = new MutableLiveData<>();

    public HomeViewModel(@NonNull GetHomeSectionsUseCase getHomeSectionsUseCase) {
        this.getHomeSectionsUseCase = getHomeSectionsUseCase;
        load();
    }

    private void load() {
        sections.setValue(getHomeSectionsUseCase.execute());
    }

    @NonNull
    public LiveData<List<HomeSection>> getSections() {
        return sections;
    }
}
