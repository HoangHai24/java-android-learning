package com.example.videoviewer.presentation.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.videoviewer.VideoViewerApplication;
import com.example.videoviewer.databinding.FragmentHomeBinding;
import com.example.videoviewer.di.AppContainer;
import com.example.videoviewer.domain.model.Category;
import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.presentation.common.ViewModelFactory;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AppContainer container =
                ((VideoViewerApplication) requireActivity().getApplication()).getAppContainer();
        HomeViewModel viewModel =
                new ViewModelProvider(this, new ViewModelFactory(container)).get(HomeViewModel.class);

        HomeSectionAdapter adapter = new HomeSectionAdapter(new HomeSectionAdapter.Listener() {
            @Override
            public void onCategoryTitleClick(@NonNull Category category) {
                Navigation.findNavController(view).navigate(
                        HomeFragmentDirections.actionHomeFragmentToListingGridFragment(
                                category.getId(), category.getTitle()));
            }

            @Override
            public void onContentClick(@NonNull ContentItem item) {
                Navigation.findNavController(view).navigate(
                        HomeFragmentDirections.actionHomeFragmentToPlayerFragment(
                                item.getHlsUrl(), item.getTitle()));
            }
        });

        binding.recyclerHome.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerHome.setAdapter(adapter);
        viewModel.getSections().observe(getViewLifecycleOwner(), adapter::submitList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
