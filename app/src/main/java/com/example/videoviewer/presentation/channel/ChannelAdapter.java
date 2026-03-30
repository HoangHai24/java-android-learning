package com.example.videoviewer.presentation.channel;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.videoviewer.databinding.ItemChannelBinding;
import com.example.videoviewer.domain.model.Channel;

import java.util.ArrayList;
import java.util.List;

public final class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.VH> {

    public interface Listener {
        void onChannelClick(@NonNull Channel channel);
    }

    private final List<Channel> channels = new ArrayList<>();
    private final Listener listener;

    public ChannelAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<Channel> newChannels) {
        channels.clear();
        channels.addAll(newChannels);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChannelBinding binding = ItemChannelBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(channels.get(position));
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    final class VH extends RecyclerView.ViewHolder {

        private final ItemChannelBinding binding;

        VH(@NonNull ItemChannelBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Channel channel) {
            binding.textName.setText(channel.getName());
            binding.getRoot().setOnClickListener(v -> listener.onChannelClick(channel));
        }
    }
}
