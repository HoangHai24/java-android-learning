package com.example.videoviewer.presentation.home;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.videoviewer.databinding.ItemCategorySectionBinding;
import com.example.videoviewer.domain.model.Category;
import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.domain.model.HomeSection;

import java.util.ArrayList;
import java.util.List;

/** Danh sách dọc: mỗi hàng là tiêu đề danh mục + RecyclerView ngang. */
public final class HomeSectionAdapter extends RecyclerView.Adapter<HomeSectionAdapter.SectionVH> {

    public interface Listener {
        void onCategoryTitleClick(@NonNull Category category);

        void onContentClick(@NonNull ContentItem item);
    }

    private final List<HomeSection> sections = new ArrayList<>();
    private final Listener listener;

    public HomeSectionAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<HomeSection> newSections) {
        sections.clear();
        sections.addAll(newSections);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SectionVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategorySectionBinding binding = ItemCategorySectionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SectionVH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SectionVH holder, int position) {
        holder.bind(sections.get(position));
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    final class SectionVH extends RecyclerView.ViewHolder {

        private final ItemCategorySectionBinding binding;

        SectionVH(@NonNull ItemCategorySectionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull HomeSection section) {
            Category category = section.getCategory();
            binding.textCategoryTitle.setText(category.getTitle());
            binding.textCategoryTitle.setOnClickListener(
                    v -> listener.onCategoryTitleClick(category));

            ContentRowAdapter rowAdapter = new ContentRowAdapter(listener::onContentClick);
            rowAdapter.submitList(section.getItems());
            binding.recyclerHorizontal.setLayoutManager(
                    new LinearLayoutManager(
                            binding.getRoot().getContext(),
                            LinearLayoutManager.HORIZONTAL,
                            false));
            binding.recyclerHorizontal.setAdapter(rowAdapter);
            binding.recyclerHorizontal.setNestedScrollingEnabled(false);
        }
    }
}
