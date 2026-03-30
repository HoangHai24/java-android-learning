package com.example.videoviewer.presentation.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.videoviewer.databinding.ItemContentCardBinding;
import com.example.videoviewer.domain.model.ContentItem;

import java.util.ArrayList;
import java.util.List;

public final class ContentRowAdapter extends RecyclerView.Adapter<ContentRowAdapter.VH> {

    public interface Listener {
        void onContentClick(@NonNull ContentItem item);
    }

    private final List<ContentItem> items = new ArrayList<>();
    private final Listener listener;

    public ContentRowAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<ContentItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContentCardBinding binding = ItemContentCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    final class VH extends RecyclerView.ViewHolder {

        private final ItemContentCardBinding binding;

        VH(@NonNull ItemContentCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull ContentItem item) {
            binding.textTitle.setText(item.getTitle());
            binding.getRoot().setOnClickListener(v -> listener.onContentClick(item));
        }
    }
}
