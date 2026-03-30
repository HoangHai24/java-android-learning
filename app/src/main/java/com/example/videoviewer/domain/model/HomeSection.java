package com.example.videoviewer.domain.model;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

/** Một hàng trên Home: tiêu đề danh mục + danh sách nội dung cuộn ngang. */
public final class HomeSection {

    private final Category category;
    private final List<ContentItem> items;

    public HomeSection(@NonNull Category category, @NonNull List<ContentItem> items) {
        this.category = category;
        this.items = Collections.unmodifiableList(items);
    }

    @NonNull
    public Category getCategory() {
        return category;
    }

    @NonNull
    public List<ContentItem> getItems() {
        return items;
    }
}
