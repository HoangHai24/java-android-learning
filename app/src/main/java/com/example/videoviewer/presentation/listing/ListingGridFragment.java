package com.example.videoviewer.presentation.listing;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.videoviewer.VideoViewerApplication;
import com.example.videoviewer.databinding.FragmentListingGridBinding;
import com.example.videoviewer.di.AppContainer;
import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.domain.usecase.GetItemsByCategoryUseCase;

public class ListingGridFragment extends Fragment {

    private static final int SPAN_COUNT = 2;

    private FragmentListingGridBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentListingGridBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ListingGridFragmentArgs args = ListingGridFragmentArgs.fromBundle(requireArguments());
        if (getActivity() instanceof AppCompatActivity) {
            ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle(args.getCategoryTitle());
        }

        AppContainer container =
                ((VideoViewerApplication) requireActivity().getApplication()).getAppContainer();
        ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (modelClass != ListingViewModel.class) {
                    throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
                }
                GetItemsByCategoryUseCase useCase = container.getGetItemsByCategoryUseCase();
                ListingGridFragmentArgs a = ListingGridFragmentArgs.fromBundle(requireArguments());
                return (T) new ListingViewModel(useCase, a.getCategoryId());
            }
        };
        ListingViewModel viewModel = new ViewModelProvider(this, factory).get(ListingViewModel.class);

        ListingGridAdapter adapter = new ListingGridAdapter(item -> Navigation.findNavController(view).navigate(
                ListingGridFragmentDirections.actionListingGridFragmentToPlayerFragment(
                        item.getHlsUrl(), item.getTitle())));

        binding.recyclerListing.setLayoutManager(new GridLayoutManager(requireContext(), SPAN_COUNT));
        binding.recyclerListing.setAdapter(adapter);
        viewModel.getItems().observe(getViewLifecycleOwner(), adapter::submitList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
