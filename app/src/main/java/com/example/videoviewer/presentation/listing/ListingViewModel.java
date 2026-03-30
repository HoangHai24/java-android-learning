package com.example.videoviewer.presentation.listing;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.domain.usecase.GetItemsByCategoryUseCase;

import java.util.List;

public class ListingViewModel extends ViewModel {

    private final GetItemsByCategoryUseCase getItemsByCategoryUseCase;
    private final String categoryId;
    private final MutableLiveData<List<ContentItem>> items = new MutableLiveData<>();

    public ListingViewModel(
            @NonNull GetItemsByCategoryUseCase getItemsByCategoryUseCase,
            @NonNull String categoryId
    ) {
        this.getItemsByCategoryUseCase = getItemsByCategoryUseCase;
        this.categoryId = categoryId;
        load();
    }

    private void load() {
        items.setValue(getItemsByCategoryUseCase.execute(categoryId));
    }

    @NonNull
    public LiveData<List<ContentItem>> getItems() {
        return items;
    }
}
