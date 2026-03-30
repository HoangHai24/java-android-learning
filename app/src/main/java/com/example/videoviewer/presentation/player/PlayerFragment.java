package com.example.videoviewer.presentation.player;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

import com.example.videoviewer.databinding.FragmentPlayerBinding;

public class PlayerFragment extends Fragment {

    private FragmentPlayerBinding binding;
    private ExoPlayer player;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentPlayerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        PlayerFragmentArgs args = PlayerFragmentArgs.fromBundle(requireArguments());
        String title = args.getTitle();
        if (getActivity() instanceof AppCompatActivity) {
            ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle(title);
        }

        player = new ExoPlayer.Builder(requireContext()).build();
        binding.playerView.setPlayer(player);
        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(args.getStreamUrl()));
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (player != null) {
            player.pause();
        }
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.playerView.setPlayer(null);
        }
        if (player != null) {
            player.release();
            player = null;
        }
        binding = null;
        super.onDestroyView();
    }
}
