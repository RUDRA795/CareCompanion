package com.healthtool.carecompanionz.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.healthtool.carecompanionz.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel homeViewModel;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textHome;
        final TextView historyView = binding.textHistory;
        
        homeViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);
        homeViewModel.getHistory().observe(getViewLifecycleOwner(), historyView::setText);
        
        // Load history when fragment is created
        homeViewModel.loadHistory(requireContext());
        
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh history when returning to the fragment
        if (homeViewModel != null) {
            homeViewModel.loadHistory(requireContext());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}