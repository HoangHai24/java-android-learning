package com.example.videoviewer.presentation.channel;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.videoviewer.VideoViewerApplication;
import com.example.videoviewer.databinding.FragmentChannelBinding;
import com.example.videoviewer.di.AppContainer;
import com.example.videoviewer.domain.model.Channel;
import com.example.videoviewer.presentation.common.ViewModelFactory;

public class ChannelFragment extends Fragment {

    private static final int SPAN_COUNT = 4;

    private FragmentChannelBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentChannelBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AppContainer container =
                ((VideoViewerApplication) requireActivity().getApplication()).getAppContainer();
        ChannelViewModel viewModel =
                new ViewModelProvider(this, new ViewModelFactory(container)).get(ChannelViewModel.class);

        ChannelAdapter adapter = new ChannelAdapter(channel -> Navigation.findNavController(view).navigate(
                ChannelFragmentDirections.actionChannelFragmentToPlayerFragment(
                        channel.getStreamHlsUrl(), channel.getName())));

        binding.recyclerChannels.setLayoutManager(new GridLayoutManager(requireContext(), SPAN_COUNT));
        binding.recyclerChannels.setAdapter(adapter);
        viewModel.getChannels().observe(getViewLifecycleOwner(), adapter::submitList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
